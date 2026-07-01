
// File: service/entity/User.java
package com.newsmania.service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    // --- NEW: Preparing for the Kids Mode Feature! ---
    @Column(nullable = false)
    @Builder.Default
    private boolean kidsModeActive = false;
    // -------------------------------------------------

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // --- NEW: EMAIL VERIFICATION FIELDS ---
    @Column(nullable = false)
    @Builder.Default
    private boolean isVerified = false;

    @Column(length = 6)
    private String verificationOtp; // Stores the 6-digit code
    // --------------------------------------

    // --- SPRING SECURITY METHODS ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

//    @Override
//    public boolean isEnabled() { return true; }

    // CRITICAL FIX: Spring Security will now block login if isVerified is false!
    @Override
    public boolean isEnabled() {
        return isVerified;
    }
}