package com.mayeconcept.taskapi.common.exception;

public class ProjectArchivedException
        extends ConflictException {

    public ProjectArchivedException(String message) {
        super(message);
    }
}