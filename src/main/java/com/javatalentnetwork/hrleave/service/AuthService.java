package com.javatalentnetwork.hrleave.service;

import com.javatalentnetwork.hrleave.security.JwtTokenService;
import com.javatalentnetwork.hrleave.security.UserPrincipal;
import com.javatalentnetwork.hrleave.web.dto.TokenResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthService(AuthenticationManager authenticationManager, JwtTokenService jwtTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    public TokenResponse login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtTokenService.createToken(principal);
        return new TokenResponse(token, principal.getRole().name());
    }
}