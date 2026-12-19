package com.labtrack.sampletracking.Exceptions;

import jakarta.persistence.EntityNotFoundException;

public class TestOrderNotFoundException extends EntityNotFoundException {
    public TestOrderNotFoundException(String message) {
        super(message);
    }
}
