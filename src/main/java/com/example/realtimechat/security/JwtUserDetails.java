package com.example.realtimechat.security;

public record JwtUserDetails(
        Long userId,
        String rolesCsv
) {
}

