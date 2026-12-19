package com.labtrack.sampletracking.Exceptions;

public class InvalidStateTransitionException extends IllegalStateException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
