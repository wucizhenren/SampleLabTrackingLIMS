package com.labtrack.sampletracking.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.SpecimenOrderItemRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.service.AlertService;
import com.labtrack.sampletracking.service.SpecimenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "alert.scan-interval-ms=200",
        "alert.transport-timeout-minutes=1"
})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "LIMS_MYSQL_TEST_URL", matches = "jdbc:mysql:.+")
class MySqlWorkflowTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate database;
    @Autowired private SpecimenRepository specimenRepository;
    @Autowired private SpecimenEventRepository eventRepository;
    @Autowired private SpecimenOrderItemRepository linkRepository;
    @Autowired private SpecimenService specimenService;
    @Autowired private AlertService alertService;

    private final Deque<Runnable> cleanups = new ArrayDeque<>();

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> System.getenv("LIMS_MYSQL_TEST_URL"));
        properties.add("spring.datasource.username",
                () -> System.getenv().getOrDefault("LIMS_MYSQL_TEST_USERNAME", "root"));
        properties.add("spring.datasource.password",
                () -> System.getenv().getOrDefault("LIMS_MYSQL_TEST_PASSWORD", ""));
    }

    @AfterEach
    void cleanUpCreatedRecords() {
        while (!cleanups.isEmpty()) {
            cleanups.pop().run();
        }
    }

    @Test
    void orderSpecimenAndCompleteLifecycleArePersisted() throws Exception {
        long patientId = createPatient();
        long operatorId = createOperator();
        long doctorId = create(post("/api/doctors"), Map.of("doctorName", "Test doctor")).path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM doctor WHERE id = ?", doctorId));
        long itemId = create(post("/api/test-items/create"), Map.of(
                "itemCode", "TEST-" + UUID.randomUUID(), "itemName", "Blood count", "specimenType", "BLOOD"))
                .path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM test_item WHERE id = ?", itemId));

        JsonNode order = create(post("/api/test-orders/create"), Map.of(
                "patientId", patientId, "doctorId", doctorId, "testItemIds", List.of(itemId)));
        long orderId = order.path("id").asLong();
        cleanups.push(() -> {
            database.update("DELETE FROM order_item WHERE order_id = ?", orderId);
            database.update("DELETE FROM test_order WHERE id = ?", orderId);
        });
        long orderItemId = order.path("orderItems").path(0).path("id").asLong();
        assertThat(orderItemId).isPositive();
        assertThat(order.path("orderItems").path(0).path("testItemId").asLong()).isEqualTo(itemId);

        long specimenId = createSpecimen(patientId, operatorId, List.of(orderItemId), LocalDateTime.now().plusDays(1));
        assertThat(linkRepository.findBySpecimenId(specimenId)).singleElement()
                .satisfies(link -> assertThat(link.getOrderItemId()).isEqualTo(orderItemId));

        mvc.perform(statusChange(specimenId, operatorId, "STORED"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(409));
        assertThat(eventRepository.findBySpecimenIdOrderByEventTimeAscIdAsc(specimenId)).isEmpty();

        List<String> states = List.of("IN_TRANSIT", "RECEIVED", "PROCESSING", "TESTING", "STORED", "DISPOSED");
        for (String next : states) {
            mvc.perform(statusChange(specimenId, operatorId, next))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentStatus").value(next));
        }
        JsonNode trajectory = read(mvc.perform(get("/api/specimen-events/trajectory/{id}", specimenId))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());

        assertThat(trajectory.path("currentStatus").asText()).isEqualTo("DISPOSED");
        assertThat(trajectory.path("events")).hasSize(states.size());
        assertThat(trajectory.path("events")).extracting(event -> event.path("toStatus").asText())
                .containsExactlyElementsOf(states);
        assertThat(trajectory.path("events").path(0).path("fromStatus").asText()).isEqualTo("WAITING_TRANSPORT");
    }

    @Test
    void schedulerCreatesBothAlertsAndNeedCanBeResolved() throws Exception {
        long specimenId = createSpecimen(createPatient(), createOperator(), List.of(), LocalDateTime.now().plusDays(1));
        long operatorId = specimenRepository.findById(specimenId).orElseThrow().getCollectorId();
        mvc.perform(statusChange(specimenId, operatorId, "IN_TRANSIT")).andExpect(status().isOk());

        // Backdate a synthetic shipment and expiry instead of waiting for the configured threshold.
        database.update("UPDATE specimen_event SET event_time = ? WHERE specimen_id = ? AND to_status = 'IN_TRANSIT'",
                LocalDateTime.now().minusMinutes(2), specimenId);
        database.update("UPDATE specimen SET expire_at = ? WHERE id = ?", LocalDateTime.now().minusMinutes(1), specimenId);
        JsonNode alerts = awaitAlerts(specimenId);
        assertThat(alerts).extracting(alert -> alert.path("alertType").asText())
                .containsExactlyInAnyOrder("TRANSPORT_TIMEOUT", "SHELF_LIFE_EXPIRED");
        long alertId = alerts.path(0).path("id").asLong();
        assertThat(alertId).isPositive();

        JsonNode need = read(mvc.perform(post("/api/needs/generate/from-alert/{alertId}", alertId))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        long needId = need.path("id").asLong();
        assertThat(need.path("sourceAlertId").asLong()).isEqualTo(alertId);
        mvc.perform(post("/api/needs/{id}/send", needId)).andExpect(status().isOk());
        mvc.perform(post("/api/needs/{id}/receive", needId)).andExpect(status().isOk());
        mvc.perform(patch("/api/needs/{id}/handler", needId).param("handlerId", Long.toString(operatorId)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.needStatus").value("PROCESSING"));
        mvc.perform(patch("/api/needs/{id}/status", needId).param("newStatus", "COMPLETED"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/needs/{id}/complete", needId).param("handleResult", "Replacement requested"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.needStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.handleResult").value("Replacement requested"));
        mvc.perform(patch("/api/alerts/{id}/status", alertId).param("newStatus", "RESOLVED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.alertStatus").value("RESOLVED"));

        alertService.scanAllSpecimens();

        assertThat(queryAlerts(specimenId)).extracting(alert -> alert.path("id").asLong())
                .containsExactlyInAnyOrder(alerts.path(0).path("id").asLong(), alerts.path(1).path("id").asLong());
        assertThat(database.queryForObject("SELECT handle_result FROM need WHERE id = ?", String.class, needId))
                .isEqualTo("Replacement requested");
    }

    @Test
    void eventInsertFailureRollsBackSpecimenStateAndLocation() throws Exception {
        long patientId = createPatient();
        long operatorId = createOperator();
        long specimenId = createSpecimen(patientId, operatorId, List.of(), LocalDateTime.now().plusDays(1));
        SpecimenStatusRequest request = new SpecimenStatusRequest();
        request.setTargetStatus("IN_TRANSIT");
        request.setOperatorId(operatorId);
        request.setLocation("Dispatch");
        // Call the service directly to force a database insert failure after MVC validation would normally run.
        request.setDescription("x".repeat(501));

        assertThatThrownBy(() -> specimenService.updateSpecimenStatus(specimenId, request))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(specimenRepository.findById(specimenId)).hasValueSatisfying(specimen -> {
            assertThat(specimen.getCurrentStatus()).isEqualTo("WAITING_TRANSPORT");
            assertThat(specimen.getCurrentLocation()).isNull();
        });
        assertThat(eventRepository.findBySpecimenIdOrderByEventTimeAscIdAsc(specimenId)).isEmpty();
    }

    private long createPatient() throws Exception {
        long id = create(post("/api/patients/create"), Map.of("patientName", "Test patient")).path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM patient WHERE id = ?", id));
        return id;
    }

    private long createOperator() throws Exception {
        long id = create(post("/api/operators/create"), Map.of("operatorName", "Test operator")).path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM operator_user WHERE id = ?", id));
        return id;
    }

    private long createSpecimen(long patientId, long operatorId, List<Long> orderItems, LocalDateTime expiresAt)
            throws Exception {
        long id = create(post("/api/specimens/create"), Map.of(
                "patientId", patientId, "collectorId", operatorId, "specimenType", "BLOOD",
                "orderItemIds", orderItems, "expireAt", expiresAt.toString())).path("id").asLong();
        cleanups.push(() -> {
            database.update("UPDATE specimen SET current_status = 'CANCELLED' WHERE id = ?", id);
            database.update("DELETE FROM need WHERE specimen_id = ?", id);
            database.update("DELETE FROM alert WHERE specimen_id = ?", id);
            database.update("DELETE FROM specimen_event WHERE specimen_id = ?", id);
            database.update("DELETE FROM specimen_order_item WHERE specimen_id = ?", id);
            database.update("DELETE FROM specimen WHERE id = ?", id);
        });
        return id;
    }

    private MockHttpServletRequestBuilder statusChange(long specimenId, long operatorId, String next) throws Exception {
        return patch("/api/specimens/updatestatus/{id}", specimenId).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("targetStatus", next, "operatorId", operatorId)));
    }

    private JsonNode create(MockHttpServletRequestBuilder request, Map<String, ?> fields) throws Exception {
        return read(mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(fields)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    private JsonNode awaitAlerts(long specimenId) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(8).toNanos();
        JsonNode alerts = queryAlerts(specimenId);
        while (alerts.size() < 2 && System.nanoTime() < deadline) {
            Thread.sleep(100);
            alerts = queryAlerts(specimenId);
        }
        return alerts;
    }

    private JsonNode queryAlerts(long specimenId) throws Exception {
        return read(mvc.perform(get("/api/alerts/specimen/{id}", specimenId)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private JsonNode read(String body) throws Exception {
        return json.readTree(body);
    }
}
