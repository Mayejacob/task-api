package com.mayeconcept.taskapi.common.exception;

public class DuplicateResourceException
        extends ConflictException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}