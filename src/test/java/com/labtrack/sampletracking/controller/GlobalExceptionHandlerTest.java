package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import com.labtrack.sampletracking.Exceptions.SpecimenNotFoundException;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.service.SpecimenEventService;
import com.labtrack.sampletracking.service.SpecimenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({SpecimenController.class, SpecimenEventController.class})
class GlobalExceptionHandlerTest {
    @Autowired private MockMvc mvc;
    @MockBean private SpecimenService specimens;
    @MockBean private SpecimenEventService events;

    @Test
    void malformedJsonProducesStructuredBadRequestBeforeServiceCall() throws Exception {
        mvc.perform(post("/api/specimens/create").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("Bad Request"))
                .andExpect(jsonPath("$.errorCode").value(400))
                .andExpect(jsonPath("$.message").value("Request body is missing or invalid."))
                .andExpect(jsonPath("$.time").isString());
        verifyNoInteractions(specimens);
    }

    @Test
    void beanValidationIncludesMessagesForBothInvalidFields() throws Exception {
        mvc.perform(patch("/api/specimens/updatestatus/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetStatus":"","operatorId":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(400))
                .andExpect(jsonPath("$.message", containsString("targetStatus")))
                .andExpect(jsonPath("$.message", containsString("operatorId")));
        verifyNoInteractions(specimens);
    }

    @Test
    void parameterConstraintFailureUsesTheSameBadRequestFormat() throws Exception {
        mvc.perform(post("/api/specimen-events/create")
                        .param("specimenId", "4").param("eventType", "NOTE").param("operatorId", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(400))
                .andExpect(jsonPath("$.message", containsString("operatorId")));
        verifyNoInteractions(events);
    }

    @Test
    void invalidBusinessArgumentUsesTheSameBadRequestFormat() throws Exception {
        LocalDateTime start = LocalDateTime.of(2025, 6, 1, 10, 0);
        LocalDateTime end = start.minusHours(1);
        when(events.getEventsByTimeRange(start, end))
                .thenThrow(new IllegalArgumentException("Start time cannot be after end time"));

        mvc.perform(get("/api/specimen-events/bytime")
                        .param("startTime", start.toString()).param("endTime", end.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(400))
                .andExpect(jsonPath("$.message").value("Start time cannot be after end time"));
    }

    @Test
    void domainNotFoundExceptionUsesShared404Handler() throws Exception {
        when(specimens.getSpecimenById(4L)).thenThrow(new SpecimenNotFoundException("Specimen not found with ID: 4"));

        mvc.perform(get("/api/specimens/getspecimen/4"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("Not Found"))
                .andExpect(jsonPath("$.errorCode").value(404))
                .andExpect(jsonPath("$.message").value("Specimen not found with ID: 4"))
                .andExpect(jsonPath("$.time").isString());
    }

    @Test
    void illegalTransitionReturns409AndKeepsTheBusinessReason() throws Exception {
        when(specimens.updateSpecimenStatus(eq(4L), any(SpecimenStatusRequest.class)))
                .thenThrow(new InvalidStateTransitionException("Invalid specimen status transition"));

        mvc.perform(patch("/api/specimens/updatestatus/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetStatus":"STORED","operatorId":1}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("Conflict"))
                .andExpect(jsonPath("$.errorCode").value(409))
                .andExpect(jsonPath("$.message").value("Invalid specimen status transition"));
    }

    @Test
    void manualEventRouteRejectsLifecycleTransitionWithoutWritingEvent() throws Exception {
        mvc.perform(post("/api/specimen-events/create").param("specimenId", "4")
                        .param("eventType", "STATUS_CHANGED").param("operatorId", "1")
                        .param("toStatus", "STORED"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(409));
        verifyNoInteractions(events);
    }

    @Test
    void databaseConstraintReturnsSafeConflictMessage() throws Exception {
        when(specimens.updateQualityStatus(4L, "QUALIFIED"))
                .thenThrow(new DataIntegrityViolationException("Internal constraint identifier"));

        mvc.perform(patch("/api/specimens/updatequalitystatus/4").param("qualityStatus", "QUALIFIED"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(409))
                .andExpect(jsonPath("$.message").value("The operation conflicts with a database constraint."));
    }

    @Test
    void preservesStatusAndAllowHeaderForUnsupportedHttpMethod() throws Exception {
        mvc.perform(get("/api/specimens/create"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("POST")))
                .andExpect(jsonPath("$.errorCode").value(405));
    }

    @Test
    void unexpectedErrorReturnsGenericMessage() throws Exception {
        when(specimens.getSpecimenById(4L)).thenThrow(new IllegalStateException("Internal failure details"));

        mvc.perform(get("/api/specimens/getspecimen/4"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value("Internal Server Error"))
                .andExpect(jsonPath("$.errorCode").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected server error occurred."));
    }
}
