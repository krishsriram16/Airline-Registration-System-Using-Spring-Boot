package com.krish.arms.service;

import com.krish.arms.user.Role;
import com.krish.arms.config.JwtService;
import com.krish.arms.dto.AuthenticationRequest;
import com.krish.arms.dto.AuthenticationResponse;
import com.krish.arms.dto.RegisterRequest;
import com.krish.arms.entity.User;
import com.krish.arms.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;




    private final AuthenticationManager authenticationManager;


    public AuthenticationResponse registerUser(RegisterRequest request) {
        var user = User.builder()
                .firstName(request.getFirstname())
                .lastName(request.getLastname())
//                .email(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER)
                .build();
       var exsitUser = repository.findByEmail(user.getEmail());
       if(exsitUser.isPresent()){
           return null;
       }
        repository.save(user);
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        try {
            // First check if user exists
            var userOptional = repository.findByEmail(request.getEmail());
            if (userOptional.isEmpty()) {
                throw new RuntimeException("Invalid email or password");
            }

            // Attempt authentication
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // If we get here, authentication was successful
            var user = userOptional.get();
            var jwtToken = jwtService.generateToken(user);

            return AuthenticationResponse.builder()
                    .token(jwtToken)
                    .build();

        } catch (Exception e) {
            // Log the actual error for debugging
            System.out.println("Authentication error: " + e.getMessage());
            // But always return the same generic message to the user
            throw new RuntimeException("Invalid email or password");
        }
    }

}

    
