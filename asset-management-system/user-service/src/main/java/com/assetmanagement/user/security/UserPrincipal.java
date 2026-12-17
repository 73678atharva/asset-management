package com.assetmanagement.user.security;

import com.assetmanagement.user.entity.User;
import com.assetmanagement.user.Enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash; // null for JWT-authenticated requests
    private final Role role;
    private final boolean active;

    private UserPrincipal(Long id, String email, String passwordHash, Role role, boolean active) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    /** Used during login, where the password hash is needed for matching. */
    public static UserPrincipal from(User user) {
        return new UserPrincipal(user.getId(), user.getEmail(), user.getPasswordHash(),
                user.getRole(), user.isActive());
    }

    /**
     * Used for JWT authentication. The token is trusted only after its signature is verified.
     * No database lookup happens here, which keeps the service stateless.
     */
    public static UserPrincipal fromToken(Long id, String email, Role role) {
        return new UserPrincipal(id, email, null, role, true);
    }

    public Long getId() { return id; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }

    @Override
    public String getUsername() { return email; }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring's hasRole('ADMIN') expects the ROLE_ prefix
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}