package com.javatalentnetwork.hrleave.web.dto;

public class TokenResponse {

    private final String accessToken;
    private final String tokenType;
    private final String role;

    public TokenResponse(String accessToken, String role) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.role = role;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getRole() {
        return role;
    }
}