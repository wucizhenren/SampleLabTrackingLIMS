package com.labtrack.sampletracking.Exceptions;

import jakarta.persistence.EntityNotFoundException;

public class AlertNotFoundException extends EntityNotFoundException {
    public AlertNotFoundException(String message) {
        super(message);
    }
}
