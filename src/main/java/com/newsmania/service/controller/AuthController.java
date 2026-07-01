// File: service/controller/AuthController.java
package com.newsmania.service.controller;

import com.newsmania.service.dto.AuthenticationRequest;
import com.newsmania.service.dto.AuthenticationResponse;
import com.newsmania.service.dto.RegisterRequest;
import com.newsmania.service.dto.VerifyOtpRequest;
import com.newsmania.service.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allows Flutter to talk to this API
public class AuthController {

    private final AuthenticationService service;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody RegisterRequest request
    ) {
        try {
            return ResponseEntity.ok(service.register(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request
    ) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthenticationResponse> verifyOtp(
            @RequestBody VerifyOtpRequest request
    ) {
        try {
            return ResponseEntity.ok(service.verifyOtp(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    AuthenticationResponse.builder().message(e.getMessage()).build()
            );
        }
    }
}