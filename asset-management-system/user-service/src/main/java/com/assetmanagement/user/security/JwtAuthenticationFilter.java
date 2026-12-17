package com.assetmanagement.user.security;

import com.assetmanagement.user.Enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String ERROR_ATTRIBUTE = "auth.errorCode";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            authenticate(request, header.substring(BEARER_PREFIX.length()).trim());
        }
        chain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, String token) {
        try {
            Claims claims = jwtService.parse(token);
            UserPrincipal principal = UserPrincipal.fromToken(
                    extractUserId(claims), claims.getSubject(), extractRole(claims));
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        } catch (ExpiredJwtException ex) {
            request.setAttribute(ERROR_ATTRIBUTE, "TOKEN_EXPIRED");
        } catch (JwtException | IllegalArgumentException ex) {
            // Covers bad signature, malformed token, missing claims, and unknown role names
            request.setAttribute(ERROR_ATTRIBUTE, "TOKEN_INVALID");
        }
    }

    private Long extractUserId(Claims claims) {
        Object value = claims.get("userId");
        if (!(value instanceof Number number)) {
            throw new JwtException("Missing userId claim");
        }
        return number.longValue();
    }

    private Role extractRole(Claims claims) {
        String roleName = claims.get("role", String.class);
        if (roleName == null) {
            throw new JwtException("Missing role claim");
        }
        return Role.valueOf(roleName);
    }
}