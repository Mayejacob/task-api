package com.mayeconcept.taskapi.service;

import com.mayeconcept.taskapi.dto.request.RegisterRequest;
import com.mayeconcept.taskapi.dto.response.UserResponse;
import com.mayeconcept.taskapi.model.User;
import com.mayeconcept.taskapi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest input){
        String hash = passwordEncoder.encode(input.password());

        User user = userRepository.saveAndFlush(
                new User(
                        input.name(),
                        input.email(),
                        hash
                )
        );
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }
}
