package com.newsmania.service.service;

import com.newsmania.service.dto.AuthenticationRequest;
import com.newsmania.service.dto.AuthenticationResponse;
import com.newsmania.service.dto.RegisterRequest;
import com.newsmania.service.dto.VerifyOtpRequest;
import com.newsmania.service.entity.User;
import com.newsmania.service.repository.UserRepository;
import com.newsmania.service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService; // Inject our new EmailService!

    public AuthenticationResponse register(RegisterRequest request) {
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use!");
        }

        // 1. Generate a random 6-digit OTP
        String generatedOtp = String.format("%06d", new Random().nextInt(999999));

        // 2. Create the user (isVerified defaults to false)
        var user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .verificationOtp(generatedOtp)
                .build();

        repository.save(user);

        // 3. Send the OTP via Email
        emailService.sendOtpEmail(user.getEmail(), generatedOtp);

        // 4. Return a success message WITHOUT the token
        return AuthenticationResponse.builder()
                .message("Registration successful! Please check your email for the OTP.")
                .build();
    }


    public AuthenticationResponse verifyOtp(VerifyOtpRequest request) {
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isVerified()) {
            throw new RuntimeException("Account is already verified");
        }

        if (request.getOtp().equals(user.getVerificationOtp())) {
            user.setVerified(true);
            user.setVerificationOtp(null);
            repository.save(user);

            // Now we can safely give them their JWT token!
            var jwtToken = jwtService.generateToken(user);
            return AuthenticationResponse.builder()
                    .token(jwtToken)
                    .message("Account verified successfully!")
                    .build();
        } else {
            throw new RuntimeException("Invalid OTP. Please try again.");
        }
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        var user = repository.findByEmail(request.getEmail()).orElseThrow();
        var jwtToken = jwtService.generateToken(user);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .message("Login successful!")
                .build();
    }
}