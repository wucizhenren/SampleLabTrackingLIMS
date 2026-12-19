package com.labtrack.sampletracking.Exceptions;

import jakarta.persistence.EntityNotFoundException;

public class SpecimenNotFoundException extends EntityNotFoundException {
    public SpecimenNotFoundException(String message) {
        super(message);
    }
}
