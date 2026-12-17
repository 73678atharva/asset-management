package com.assetmanagement.user.service.impl;

import com.assetmanagement.user.dto.request.LoginRequest;
import com.assetmanagement.user.dto.response.LoginResponse;
import com.assetmanagement.user.exception.ApiException;
import com.assetmanagement.user.security.JwtService;
import com.assetmanagement.user.security.UserPrincipal;
import com.assetmanagement.user.service.AuthService;
import com.assetmanagement.user.util.UserIdentifiers;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // Throws BadCredentialsException on wrong email or password. GlobalExceptionHandler maps it to 401.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        UserIdentifiers.normalizeEmail(request.email()), request.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        // Checked only after the password matched, so an unknown or wrong-password attempt
        // cannot reveal whether an account exists or is disabled.
        if (!principal.isActive()) {
            throw ApiException.forbidden("ACCOUNT_INACTIVE", "This account is inactive");
        }

        return new LoginResponse(
                jwtService.generateToken(principal),
                "Bearer",
                jwtService.getExpirationSeconds());
    }
}