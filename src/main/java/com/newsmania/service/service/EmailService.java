package com.newsmania.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendOtpEmail(String toEmail, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@newsmania.com"); // This is just a display name
            message.setTo(toEmail);
            message.setSubject("Verify Your Newsmania Account");
            message.setText("Welcome to Newsmania!\n\n" +
                    "Your 6-digit verification code is: " + otp + "\n\n" +
                    "Please enter this code in the app to activate your account. " +
                    "This code is confidential. Do not share it with anyone.");

            mailSender.send(message);
            log.info("OTP email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send OTP email to: {}", toEmail, e);
            throw new RuntimeException("Could not send verification email. Please try again.");
        }
    }
}