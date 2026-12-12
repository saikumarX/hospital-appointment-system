package com.hospital.auth.dto;

/** Sent back after register/login. The frontend stores the token and sends it as "Authorization: Bearer <token>". */
public record AuthResponse(String token, Long userId, String name, String email, String role) {
}
