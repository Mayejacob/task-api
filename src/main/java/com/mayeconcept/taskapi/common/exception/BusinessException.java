package com.mayeconcept.taskapi.common.exception;

public class BusinessException
        extends IllegalArgumentException {

    public BusinessException(String message) {
        super(message);
    }
}