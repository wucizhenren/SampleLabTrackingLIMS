package com.labtrack.sampletracking.Exceptions;

import jakarta.persistence.EntityNotFoundException;

public class NeedNotFoundException extends EntityNotFoundException {
    public NeedNotFoundException(String message) {
        super(message);
    }
}
