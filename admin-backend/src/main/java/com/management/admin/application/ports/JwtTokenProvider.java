package com.management.admin.application.ports;

public interface JwtTokenProvider {
    String generateToken(String username);
    String getUsernameFromToken(String token);
    boolean validateToken(String token);
    boolean isTokenExpired(String token);
}