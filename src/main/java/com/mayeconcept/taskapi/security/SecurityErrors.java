package com.mayeconcept.taskapi.security;

import com.mayeconcept.taskapi.common.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;


@Component
public record SecurityErrors(ObjectMapper mapper)
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(
            HttpServletRequest req,
            HttpServletResponse res,
            AuthenticationException ex
    ) throws IOException {

        boolean missing =
                req.getHeader("Authorization") == null;

        res.setHeader("WWW-Authenticate", "Bearer");

        write(res, missing

                        ? ApiResponse.failed(
                        401,
                        "Please sign in",
                null
                )

                        : ApiResponse.failed(
                        401,
                        "Invalid or expired access token",
                null
                )
        );
    }

    @Override
    public void handle(
            HttpServletRequest req,
            HttpServletResponse res,
            AccessDeniedException ex
    ) throws IOException {

        write(
                res,
                ApiResponse.failed(
                        403,
                        "Insufficient permissions",
                        null
                )
        );
    }

    private void write(
            HttpServletResponse res,
            ApiResponse<Void> body
    ) throws IOException {

        res.setStatus(body.statusCode());

        res.setContentType("application/json");

        mapper.writeValue(
                res.getOutputStream(),
                body
        );
    }
}