package com.mayeconcept.taskapi.common.exception;

import com.mayeconcept.taskapi.common.response.ApiResponse;
import com.mayeconcept.taskapi.common.response.ApiResponse.Issue;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode code,
            WebRequest request
    ){
        var status = HttpStatus.resolve(code.value());
        String message = status == null ? "Request Failed" : status.getReasonPhrase();
        List<ApiResponse.Issue> issues = List.of();
        if(ex instanceof MethodArgumentNotValidException invalid){
            message = "Validation Failed";
            issues = invalid.getBindingResult().getFieldErrors().stream().map(
                    e -> new Issue(e.getField(), e.getDefaultMessage())
            ).toList();
        }else if(ex instanceof HandlerMethodValidationException invalid && !invalid.isForReturnValue()) {
            message = "Validation Failed";
            issues = invalid.getParameterValidationResults().stream().flatMap(
                    result -> result.getResolvableErrors().stream().map(
                            error -> new Issue(result.getMethodParameter().getParameterName(), error.getDefaultMessage()))).toList();
        }else if(ex instanceof MethodArgumentTypeMismatchException invalid){
            issues = List.of(new Issue(invalid.getName(), "Invalid Value"));
        }else if(ex instanceof ResponseStatusException failure && code.value() == 404){
            message = "Project not found".equals(failure.getReason()) ? "Project not found" : "Not found";
        }
        return new ResponseEntity<>(ApiResponse.failed(
                code.value(),
                message,
                issues
        ), headers, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> unexpected(Exception ex){
        logger.error("Unhandled request failure", ex);
        return ResponseEntity.internalServerError().body(ApiResponse.failed(500, "Internal server error",List.of()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> databseConflict(
            DataIntegrityViolationException ex
    ){
        for (
                Throwable cause = ex;
                cause != null;
                cause = cause.getCause()
        ){
            if(cause instanceof ConstraintViolationException violation
                    && "uq_users_email".equals(violation.getConstraintName()
            )){
                return ResponseEntity.status(409).body(
                        ApiResponse.failed(
                                409,
                                "Email already exists",
                                List.of()
                        )
                );
            }
        }
        return unexpected(ex);
    }
}