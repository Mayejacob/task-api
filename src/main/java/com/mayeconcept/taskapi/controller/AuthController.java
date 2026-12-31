package com.mayeconcept.taskapi.controller;

import com.mayeconcept.taskapi.common.response.ApiResponse;
import com.mayeconcept.taskapi.dto.request.RegisterRequest;
import com.mayeconcept.taskapi.dto.response.UserResponse;
import com.mayeconcept.taskapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> register(
            @Valid @RequestBody RegisterRequest input
            ){
        UserResponse userdata = authService.register(input);

        return ApiResponse.created(
                "Account created Successfully",
                userdata
        );
    }
}
