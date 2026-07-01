package com.newsmania.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {
    private String token; // This is the JWT we send back to Flutter!
    private String message; // NEW: To tell the frontend "OTP Sent!" or "Success"
}