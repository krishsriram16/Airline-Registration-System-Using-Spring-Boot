package com.krish.arms.controller;

import com.krish.arms.dto.AuthenticationRequest;
import com.krish.arms.dto.AuthenticationResponse;
import com.krish.arms.dto.RegisterRequest;
import com.krish.arms.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

// AuthenticationController.java
// This controller handles user authentication, registration, and login endpoints for the airline booking system.
// It provides API endpoints for user login, registration, and authentication responses.

@Controller
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService service;

    @GetMapping("/login")
    public String login() {
        return "User/login";
    }

    @GetMapping("/registration")
    public String registration() {
        return "User/registration";
    }

    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<AuthenticationResponse> registerUser(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(service.registerUser(request));
    }

    @PostMapping("/authenticate")
    @ResponseBody
    public ResponseEntity<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {
        try {
            AuthenticationResponse response = service.authenticate(request);
            response.setRedirectUrl("/user/my-flights");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
