// File: service/controller/UserController.java
package com.newsmania.service.controller;

import com.newsmania.service.entity.User;
import com.newsmania.service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;

    // Helper to get logged-in user
    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElse(null);
    }

    // 1. Get current Kids Mode Status
    @GetMapping("/kids-mode")
    public ResponseEntity<Map<String, Boolean>> getKidsModeStatus() {
        User user = getAuthenticatedUser();
        if (user == null) return ResponseEntity.ok(Map.of("kidsModeActive", false));

        return ResponseEntity.ok(Map.of("kidsModeActive", user.isKidsModeActive()));
    }

    // 2. Toggle Kids Mode ON/OFF
    @PostMapping("/kids-mode/toggle")
    public ResponseEntity<Map<String, Object>> toggleKidsMode() {
        User user = getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        // Flip the boolean
        boolean newState = !user.isKidsModeActive();
        user.setKidsModeActive(newState);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Kids Mode updated successfully",
                "kidsModeActive", newState
        ));
    }
}