package com.assetmanagement.user.security;

import com.assetmanagement.user.exception.ErrorResponseWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ErrorResponseWriter writer;

    public CustomAuthenticationEntryPoint(ErrorResponseWriter writer) {
        this.writer = writer;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object reason = request.getAttribute(JwtAuthenticationFilter.ERROR_ATTRIBUTE);
        String code = reason != null ? reason.toString() : "AUTHENTICATION_REQUIRED";

        String message = switch (code) {
            case "TOKEN_EXPIRED" -> "Access token has expired. Log in again.";
            case "TOKEN_INVALID" -> "Access token is invalid";
            default -> "Authentication is required";
        };
        writer.write(request, response, HttpStatus.UNAUTHORIZED, code, message);
    }
}