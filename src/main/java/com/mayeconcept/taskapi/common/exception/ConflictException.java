package com.mayeconcept.taskapi.common.exception;

public class ConflictException
        extends IllegalStateException {

    public ConflictException(String message) {
        super(message);
    }
}