package com.labtrack.sampletracking.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.repository.AlertRepository;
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
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
    @Autowired private AlertRepository alertRepository;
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

        JsonNode orders = getList(get("/api/test-orders"));
        assertThat(orders).filteredOn(entry -> entry.path("id").asLong() == orderId).singleElement()
                .satisfies(entry -> {
                    assertThat(entry.path("orderItems").path(0).path("id").asLong()).isEqualTo(orderItemId);
                    assertThat(entry.path("orderItems").path(0).path("itemName").asText()).isEqualTo("Blood count");
                });
        assertThat(getList(get("/api/test-orders/search").param("patientId", Long.toString(patientId))))
                .extracting(entry -> entry.path("id").asLong()).containsExactly(orderId);
        assertThat(getList(get("/api/test-orders/search").param("doctorId", Long.toString(doctorId))))
                .extracting(entry -> entry.path("id").asLong()).containsExactly(orderId);
        mvc.perform(get("/api/test-orders/search")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/test-orders/search").param("patientId", Long.toString(patientId))
                .param("doctorId", Long.toString(doctorId))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/test-orders/search").param("patientId", Long.toString(patientId))
                .param("doctorId", "")).andExpect(status().isBadRequest());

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
    void listEndpointsCombineOptionalNeedAndAlertFilters() throws Exception {
        long patientId = createPatient();
        long operatorId = createOperator();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(1);
        long firstSpecimenId = createSpecimen(patientId, operatorId, List.of(), expiresAt);
        long secondSpecimenId = createSpecimen(patientId, operatorId, List.of(), expiresAt);
        String specimenFilter = Long.toString(firstSpecimenId);

        long pendingNeed = create(post("/api/needs"), Map.of(
                "specimenId", firstSpecimenId, "reasonType", "TRANSPORT_TIMEOUT")).path("id").asLong();
        long sentNeed = create(post("/api/needs"), Map.of(
                "specimenId", secondSpecimenId, "reasonType", "HEMOLYSIS")).path("id").asLong();
        mvc.perform(post("/api/needs/{id}/send", sentNeed)).andExpect(status().isOk());

        assertThat(getList(get("/api/needs"))).extracting(entry -> entry.path("id").asLong())
                .contains(pendingNeed, sentNeed);
        assertThat(getList(get("/api/needs").param("specimenId", specimenFilter)))
                .extracting(entry -> entry.path("id").asLong()).containsExactly(pendingNeed);
        assertThat(getList(get("/api/needs").param("needStatus", "PENDING")))
                .extracting(entry -> entry.path("id").asLong()).contains(pendingNeed).doesNotContain(sentNeed);
        assertThat(getList(get("/api/needs").param("reasonType", "TRANSPORT_TIMEOUT")))
                .extracting(entry -> entry.path("id").asLong()).contains(pendingNeed).doesNotContain(sentNeed);
        assertThat(getList(get("/api/needs").param("specimenId", specimenFilter)
                .param("needStatus", "PENDING").param("reasonType", "HEMOLYSIS"))).isEmpty();

        long pendingAlert = saveAlert(firstSpecimenId, "TRANSPORT_TIMEOUT", "PENDING");
        long resolvedAlert = saveAlert(firstSpecimenId, "TRANSPORT_TIMEOUT", "RESOLVED");
        long otherTypeAlert = saveAlert(firstSpecimenId, "SHELF_LIFE_EXPIRED", "PENDING");
        long processingAlert = saveAlert(secondSpecimenId, "TRANSPORT_TIMEOUT", "PROCESSING");

        assertThat(getList(get("/api/alerts"))).extracting(entry -> entry.path("id").asLong())
                .contains(pendingAlert, resolvedAlert, otherTypeAlert, processingAlert);
        assertThat(getList(get("/api/alerts").param("specimenId", specimenFilter)))
                .extracting(entry -> entry.path("id").asLong())
                .containsExactly(pendingAlert, resolvedAlert, otherTypeAlert);
        assertThat(getList(get("/api/alerts").param("alertStatus", "ACTIVE")))
                .extracting(entry -> entry.path("id").asLong())
                .contains(pendingAlert, otherTypeAlert, processingAlert).doesNotContain(resolvedAlert);
        assertThat(getList(get("/api/alerts").param("alertType", "TRANSPORT_TIMEOUT")))
                .extracting(entry -> entry.path("id").asLong())
                .contains(pendingAlert, resolvedAlert, processingAlert).doesNotContain(otherTypeAlert);
        assertThat(getList(get("/api/alerts").param("alertStatus", "ACTIVE").param("alertType", "TRANSPORT_TIMEOUT")))
                .extracting(entry -> entry.path("id").asLong())
                .contains(pendingAlert, processingAlert).doesNotContain(resolvedAlert, otherTypeAlert);
        assertThat(getList(get("/api/alerts").param("specimenId", specimenFilter)
                .param("alertStatus", "ACTIVE").param("alertType", "TRANSPORT_TIMEOUT")))
                .extracting(entry -> entry.path("id").asLong()).containsExactly(pendingAlert);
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
    void specimenAndEventEndpointsPersistOptionalNodeReferences() throws Exception {
        long originId = createSceneNode();
        long destinationId = createSceneNode();
        long patientId = createPatient();
        long operatorId = createOperator();
        long specimenId = create(post("/api/specimens/create"), Map.of(
                "patientId", patientId, "collectorId", operatorId, "specimenType", "BLOOD",
                "currentNodeId", originId, "currentLocation", "Collection desk")).path("id").asLong();
        registerSpecimenCleanup(specimenId);

        mvc.perform(put("/api/specimens/updatespecimen/{id}", specimenId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("specimenType", "BLOOD", "currentLocation", "Desk"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentNodeId").value(originId));

        mvc.perform(patch("/api/specimens/updatestatus/{id}", specimenId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("targetStatus", "IN_TRANSIT",
                                "operatorId", operatorId, "toNodeId", Long.MAX_VALUE))))
                .andExpect(status().isNotFound());
        assertThat(eventRepository.findBySpecimenIdOrderByEventTimeAscIdAsc(specimenId)).isEmpty();

        mvc.perform(patch("/api/specimens/updatestatus/{id}", specimenId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("targetStatus", "IN_TRANSIT", "operatorId", operatorId,
                                "toNodeId", destinationId, "location", "Dispatch desk"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentNodeId").value(destinationId))
                .andExpect(jsonPath("$.currentLocation").value("Dispatch desk"));

        mvc.perform(post("/api/specimen-events/create")
                        .param("specimenId", Long.toString(specimenId))
                        .param("operatorId", Long.toString(operatorId))
                        .param("eventType", "NOTE")
                        .param("fromNodeId", Long.toString(destinationId))
                        .param("location", "Manual note"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fromNodeId").value(destinationId))
                .andExpect(jsonPath("$.toNodeId").value(nullValue()))
                .andExpect(jsonPath("$.location").value("Manual note"));

        mvc.perform(get("/api/specimen-events/trajectory/{id}", specimenId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentNodeId").value(destinationId))
                .andExpect(jsonPath("$.events[0].fromNodeId").value(originId))
                .andExpect(jsonPath("$.events[0].toNodeId").value(destinationId))
                .andExpect(jsonPath("$.events[0].location").value("Dispatch desk"));

        mvc.perform(put("/api/specimens/updatespecimen/{id}", specimenId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"specimenType":"BLOOD","currentNodeId":null,"currentLocation":"Off site"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentNodeId").value(nullValue()))
                .andExpect(jsonPath("$.currentLocation").value("Off site"));
    }

    @Test
    void eventInsertFailureRollsBackSpecimenStateAndLocation() throws Exception {
        long destinationId = createSceneNode();
        long patientId = createPatient();
        long operatorId = createOperator();
        long specimenId = createSpecimen(patientId, operatorId, List.of(), LocalDateTime.now().plusDays(1));
        SpecimenStatusRequest request = new SpecimenStatusRequest();
        request.setTargetStatus("IN_TRANSIT");
        request.setOperatorId(operatorId);
        request.setLocation("Dispatch");
        request.setToNodeId(destinationId);
        // Call the service directly to force a database insert failure after MVC validation would normally run.
        request.setDescription("x".repeat(501));

        assertThatThrownBy(() -> specimenService.updateSpecimenStatus(specimenId, request))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(specimenRepository.findById(specimenId)).hasValueSatisfying(specimen -> {
            assertThat(specimen.getCurrentStatus()).isEqualTo("WAITING_TRANSPORT");
            assertThat(specimen.getCurrentLocation()).isNull();
            assertThat(specimen.getCurrentNodeId()).isNull();
        });
        assertThat(eventRepository.findBySpecimenIdOrderByEventTimeAscIdAsc(specimenId)).isEmpty();
    }

    private long createSceneNode() throws Exception {
        String token = UUID.randomUUID().toString();
        long buildingId = create(post("/api/laboratory/buildings"),
                Map.of("buildingNo", token, "buildingName", "Test building")).path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM building WHERE id = ?", buildingId));
        long areaId = create(post("/api/laboratory/areas"),
                Map.of("buildingId", buildingId, "areaNo", token, "areaName", "Test area")).path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM laboratory_area WHERE id = ?", areaId));
        long nodeId = create(post("/api/laboratory/nodes"), Map.of(
                "areaId", areaId, "nodeNo", token, "nodeName", "Test node", "nodeType", "BENCH",
                "posX", 0, "posY", 0, "posZ", 0)).path("id").asLong();
        cleanups.push(() -> database.update("DELETE FROM scene_node WHERE id = ?", nodeId));
        return nodeId;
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
        registerSpecimenCleanup(id);
        return id;
    }

    private void registerSpecimenCleanup(long id) {
        cleanups.push(() -> {
            database.update("UPDATE specimen SET current_status = 'CANCELLED' WHERE id = ?", id);
            database.update("DELETE FROM need WHERE specimen_id = ?", id);
            database.update("DELETE FROM alert WHERE specimen_id = ?", id);
            database.update("DELETE FROM specimen_event WHERE specimen_id = ?", id);
            database.update("DELETE FROM specimen_order_item WHERE specimen_id = ?", id);
            database.update("DELETE FROM specimen WHERE id = ?", id);
        });
    }

    private MockHttpServletRequestBuilder statusChange(long specimenId, long operatorId, String next) throws Exception {
        return patch("/api/specimens/updatestatus/{id}", specimenId).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("targetStatus", next, "operatorId", operatorId)));
    }

    private JsonNode create(MockHttpServletRequestBuilder request, Map<String, ?> fields) throws Exception {
        return read(mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(fields)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    private JsonNode getList(MockHttpServletRequestBuilder request) throws Exception {
        return read(mvc.perform(request).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private long saveAlert(long specimenId, String alertType, String alertStatus) {
        Alert alert = new Alert();
        alert.setAlertNo("TEST-" + UUID.randomUUID());
        alert.setSpecimenId(specimenId);
        alert.setAlertType(alertType);
        alert.setAlertStatus(alertStatus);
        alert.setAlertTime(LocalDateTime.now());
        return alertRepository.save(alert).getId();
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
