package com.mayeconcept.taskapi.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        int statusCode,
        String message,
        T data,
        List<Issue> errors
) {

    public record Issue(
            String field,
            String message
    ){

    }

    public static <T> ApiResponse<T> ok(
            String message,
            T data
    ){
        return new ApiResponse<>(
                true,
                200,
                message,
                data,
                null
        );
    }

    public static <T> ApiResponse<T> created(
            String message,
            T data
    ){
        return new ApiResponse<>(
                true,
                201,
                message,
                data,
                null
        );
    }

    public static ApiResponse<Void> failed(
            int code,
            String message,
            List<Issue> errors
    ){
        return new ApiResponse<>(
                false,
                code,
                message,
                null,
                errors
        );
    }

}
