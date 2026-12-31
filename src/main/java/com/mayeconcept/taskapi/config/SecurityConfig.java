package com.mayeconcept.taskapi.config;

import com.mayeconcept.taskapi.common.response.ApiResponse;
import com.mayeconcept.taskapi.enums.UserStatus;
import com.mayeconcept.taskapi.repository.UserRepository;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;

import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;

import tools.jackson.databind.ObjectMapper;

import java.util.List;
import static org.springframework.security.config.Customizer.withDefaults;
import static org.springframework.http.HttpMethod.POST;

@io.swagger.v3.oas.annotations.security.SecurityScheme(
        name = "bearerAuth",
        scheme = "bearer",
        bearerFormat = "JWT",
        type = SecuritySchemeType.HTTP
)
@Configuration
public class SecurityConfig {

    @Bean
    UserDetailsService accounts(UserRepository userRepository){
        return email -> {
            var account = userRepository.findByEmailIgnoreCase(email.strip())
                    .orElseThrow(() -> new UsernameNotFoundException("Invalid Credentials"));

            return User.withUsername(account.getEmail())
                    .password(account.getPassword())
                    .roles(account.getRole().name())
                    .disabled(
                            account.getStatus() != UserStatus.ACTIVE
                    )
                    .build();
        };
    }

    @Bean
    AuthenticationManager authenticationManager(
            UserDetailsService accounts,
            PasswordEncoder passwordEncoder
    ){
        var provider = new DaoAuthenticationProvider(accounts);
        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    KeyPair signingKeys() throws Exception{
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair keys){
        var key = new RSAKey.Builder(
                (RSAPublicKey)  keys.getPublic()
        ).privateKey(keys.getPrivate()).build();

        return new NimbusJwtEncoder(
                new ImmutableJWKSet<>(new JWKSet(key))
        );
    }

    @Bean
    JwtDecoder jwtDecoder(KeyPair keys){

        var decoder = NimbusJwtDecoder
                .withPublicKey(
                        (RSAPublicKey) keys.getPublic()
                )
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer("task-api")
        );

        return decoder;
    }

    @Bean
    SecurityFilterChain security(
            HttpSecurity http,
            ObjectMapper mapper
    ) throws Exception {

        AuthenticationEntryPoint unauthorized =
                (request, response, exception) -> {

                    String message =
                            request.getHeader("Authorization") == null
                                    ? "Please sign in to access this resource"
                                    : "Invalid or expired access token";

                    response.setStatus(401);

                    response.setHeader(
                            "WWW-Authenticate",
                            "Bearer"
                    );

                    response.setContentType(
                            MediaType.APPLICATION_JSON_VALUE
                    );

                    mapper.writeValue(
                            response.getOutputStream(),
                            ApiResponse.failed(
                                    401,
                                    message,
                                    List.of()
                            )
                    );
                };

        return http

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .csrf(csrf ->
                        csrf.ignoringRequestMatchers("/api/**")
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/error",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(
                                POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        .anyRequest().authenticated()
                )

                .exceptionHandling(errors ->
                        errors.authenticationEntryPoint(unauthorized)
                )

                .oauth2ResourceServer(oauth -> oauth
                        .authenticationEntryPoint(unauthorized)
                        .jwt(withDefaults())
                )

                .build();
    }

}
