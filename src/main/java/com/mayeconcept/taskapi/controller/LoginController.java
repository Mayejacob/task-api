package com.mayeconcept.taskapi.controller;

import com.mayeconcept.taskapi.common.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;

    public LoginController(
            AuthenticationManager authenticationManager,
            JwtEncoder jwtEncoder
    ){
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    public record Login(
            @NotBlank
            @Email
            String email,

            @NotBlank
            @Size(max = 72)
            String password
    ){

        @Override
        public String toString(){
            return "Login[redacted]";
        }
    }

    public record Token(
            String accessToken,
            String tokenType,
            long expiresIn
    ){

    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(
            @Valid @RequestBody Login input
    ){
        try {
            var credentials = UsernamePasswordAuthenticationToken
                    .unauthenticated(
                            input.email(),
                            input.password()
                    );
            var user = authenticationManager.authenticate(credentials);
            var now = Instant.now();
            var expiresAt = now.plusSeconds(900);
            var claims = JwtClaimsSet.builder()
                    .issuer("task-api")
                    .subject(user.getName())
                    .issuedAt(now)
                    .expiresAt(expiresAt)
                    .build();

            String jwt = jwtEncoder.encode(
                    JwtEncoderParameters.from(claims)
            ).getTokenValue();

            var token = new Token(jwt, "Bearer", 900);
            Map<String, Object> data = Map.of(
                    "user", user,
                    "token", token,
                    "tokenType", "Bearer",
                    "expiresAt", expiresAt
            );

            return ResponseEntity.ok()
                    .header("Cache-Control", "no-store")
                    .body(
                            ApiResponse.ok(
                                    "Signed in sucessfully",
                                    data
                            )
                    );
        }catch (AuthenticationException ex){
            return ResponseEntity.status(401).body(
                    new ApiResponse<>(
                            false,
                            401,
                            "Invalid credentials",
                            null,
                            List.of()
                    )
            );
        }
    }
}
