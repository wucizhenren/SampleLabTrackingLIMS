package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SpecimenStateMachine {

    /**
     * 初始状态
     */
    private static final String INITIAL_STATUS = "WAITING_TRANSPORT";

    /**
     * 样本状态转换关系
     *
     * WAITING_TRANSPORT -> IN_TRANSIT
     * IN_TRANSIT        -> RECEIVED
     * RECEIVED          -> PROCESSING
     * PROCESSING        -> TESTING
     * TESTING           -> STORED
     * STORED            -> DISPOSED
     *
     * CANCELLED 为终止状态。
     */
    private static final Map<String, Set<String>> TRANSITIONS =
            new HashMap<>();

    static {
        TRANSITIONS.put(
                "WAITING_TRANSPORT",
                Set.of("IN_TRANSIT", "CANCELLED")
        );

        TRANSITIONS.put(
                "IN_TRANSIT",
                Set.of("RECEIVED", "CANCELLED")
        );

        TRANSITIONS.put(
                "RECEIVED",
                Set.of("PROCESSING", "CANCELLED")
        );

        TRANSITIONS.put(
                "PROCESSING",
                Set.of("TESTING", "CANCELLED")
        );

        TRANSITIONS.put(
                "TESTING",
                Set.of("STORED", "CANCELLED")
        );

        TRANSITIONS.put(
                "STORED",
                Set.of("DISPOSED")
        );

        TRANSITIONS.put(
                "DISPOSED",
                Collections.emptySet()
        );

        TRANSITIONS.put(
                "CANCELLED",
                Collections.emptySet()
        );
    }

    /**
     * 判断是否允许从当前状态转换到目标状态
     */
    public boolean canTransition(
            String currentStatus,
            String nextStatus) {

        if (currentStatus == null || nextStatus == null) {
            return false;
        }

        Set<String> nextStates =
                TRANSITIONS.get(currentStatus);

        return nextStates != null &&
                nextStates.contains(nextStatus);
    }

    /**
     * 校验状态转换
     *
     * 不允许转换时抛出 InvalidStateTransitionException。
     */
    public void validateTransition(
            String currentStatus,
            String nextStatus) {

        if (!canTransition(currentStatus, nextStatus)) {
            throw new InvalidStateTransitionException(
                    "Invalid specimen status transition: "
                            + currentStatus + " -> " + nextStatus
            );
        }
    }

    /**
     * 获取当前状态允许转换到的所有状态
     */
    public Set<String> getNextStates(String currentStatus) {

        if (currentStatus == null) {
            return Collections.emptySet();
        }

        Set<String> nextStates =
                TRANSITIONS.get(currentStatus);

        if (nextStates == null) {
            return Collections.emptySet();
        }

        return Collections.unmodifiableSet(nextStates);
    }

    /**
     * 获取样本初始状态
     */
    public String getInitialStatus() {
        return INITIAL_STATUS;
    }

    /**
     * 判断是否为终止状态
     */
    public boolean isTerminalStatus(String status) {

        return "DISPOSED".equals(status) ||
                "CANCELLED".equals(status);
    }
}
