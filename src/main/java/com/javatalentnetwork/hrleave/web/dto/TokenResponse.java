package com.javatalentnetwork.hrleave.web.dto;

public record TokenResponse(String accessToken, String tokenType, String role) {

    public TokenResponse(String accessToken, String role) {
        this(accessToken, "Bearer", role);
    }
}