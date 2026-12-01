package com.ledgerguard.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TimingEqualizedAuthService {

    private static final String DUMMY_HASH =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOHi7q6R2hJ5lG8vW2xK9pM1nQ4rS6tUy";

    private final PasswordEncoder passwordEncoder;

    public TimingEqualizedAuthService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public boolean verifyPasswordTimingSafe(String rawPassword, String storedHashOrNull) {
        if (storedHashOrNull == null || storedHashOrNull.isBlank()) {
            passwordEncoder.matches(rawPassword, DUMMY_HASH);
            return false;
        }
        return passwordEncoder.matches(rawPassword, storedHashOrNull);
    }
}