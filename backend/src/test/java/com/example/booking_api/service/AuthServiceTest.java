package com.example.booking_api.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    @Test
    void wrongEmailOrPassword_isRecognised() {
        // What RestTemplate puts in the exception message for Firebase's 400 answers
        assertTrue(AuthService.isWrongCredentials("400 Bad Request: \"{\"error\":{\"code\":400,\"message\":\"INVALID_LOGIN_CREDENTIALS\"}}\""));
        assertTrue(AuthService.isWrongCredentials("400 Bad Request: \"{\"error\":{\"message\":\"INVALID_PASSWORD\"}}\""));
        assertTrue(AuthService.isWrongCredentials("400 Bad Request: \"{\"error\":{\"message\":\"EMAIL_NOT_FOUND\"}}\""));
    }

    @Test
    void otherErrors_areNotWrongPassword() {
        assertFalse(AuthService.isWrongCredentials("400 Bad Request: \"{\"error\":{\"message\":\"API key not valid.\"}}\""));
        assertFalse(AuthService.isWrongCredentials("Missing email or password"));
        assertFalse(AuthService.isWrongCredentials(null));
    }
}
