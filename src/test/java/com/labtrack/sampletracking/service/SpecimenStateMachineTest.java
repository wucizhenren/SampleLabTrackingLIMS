package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SpecimenStateMachineTest {
    private final SpecimenStateMachine stateMachine = new SpecimenStateMachine();

    @ParameterizedTest
    @CsvSource({
            "WAITING_TRANSPORT, IN_TRANSIT",
            "IN_TRANSIT, RECEIVED",
            "RECEIVED, PROCESSING",
            "PROCESSING, TESTING",
            "TESTING, STORED",
            "STORED, DISPOSED",
            "WAITING_TRANSPORT, CANCELLED",
            "IN_TRANSIT, CANCELLED",
            "RECEIVED, CANCELLED",
            "PROCESSING, CANCELLED",
            "TESTING, CANCELLED"
    })
    void allowsDefinedLifecycleTransitions(String current, String target) {
        assertThat(stateMachine.canTransition(current, target)).isTrue();
        assertThat(stateMachine.getNextStates(current)).contains(target);
        stateMachine.validateTransition(current, target);
    }

    @ParameterizedTest
    @CsvSource({
            "WAITING_TRANSPORT, STORED",
            "IN_TRANSIT, IN_TRANSIT",
            "RECEIVED, WAITING_TRANSPORT",
            "STORED, CANCELLED",
            "DISPOSED, STORED",
            "CANCELLED, IN_TRANSIT",
            "UNKNOWN, RECEIVED",
            ", IN_TRANSIT",
            "IN_TRANSIT,"
    })
    void rejectsUndefinedLifecycleTransitions(String current, String target) {
        assertThat(stateMachine.canTransition(current, target)).isFalse();
        assertThatThrownBy(() -> stateMachine.validateTransition(current, target))
                .isInstanceOf(InvalidStateTransitionException.class)
                .hasMessageContaining(current + " -> " + target);
    }

    @Test
    void exposesInitialAndTerminalStates() {
        assertThat(stateMachine.getInitialStatus()).isEqualTo("WAITING_TRANSPORT");
        assertThat(stateMachine.getNextStates("WAITING_TRANSPORT"))
                .containsExactlyInAnyOrder("IN_TRANSIT", "CANCELLED");
        assertThat(stateMachine.isTerminalStatus("CANCELLED")).isTrue();
        assertThat(stateMachine.isTerminalStatus("DISPOSED")).isTrue();
        assertThat(stateMachine.isTerminalStatus("STORED")).isFalse();
        assertThat(stateMachine.getNextStates("DISPOSED")).isEmpty();
        assertThat(stateMachine.getNextStates(null)).isEmpty();
    }
}
