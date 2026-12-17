package com.assetmanagement.user.service;

import com.assetmanagement.user.dto.request.RegisterUserRequest;
import com.assetmanagement.user.dto.response.UserResponse;
import com.assetmanagement.user.entity.User;
import com.assetmanagement.user.Enums.Role;
import com.assetmanagement.user.exception.ApiException;
import com.assetmanagement.user.mapper.UserMapper;
import com.assetmanagement.user.repository.UserRepository;
import com.assetmanagement.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(userRepository, passwordEncoder, new UserMapper());
    }

    @Test
    void registerAlwaysCreatesEmployeeWithHashedPassword() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = service.register(
                new RegisterUserRequest("Ada", "Lovelace", "  Ada@Example.com ", "Password123"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals(Role.EMPLOYEE, saved.getRole());
        assertEquals("$2a$hashed", saved.getPasswordHash());
        assertEquals("ada@example.com", saved.getEmail());
        assertTrue(saved.getEmployeeCode().startsWith("EMP-"));
        assertEquals(Role.EMPLOYEE, response.role());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () ->
                service.register(new RegisterUserRequest("Ada", "Lovelace", "ada@example.com", "Password123")));

        assertEquals("EMAIL_ALREADY_REGISTERED", ex.getCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void adminCannotDeactivateOwnAccount() {
        User admin = new User("Root", "Admin", "root@example.com", "hash", "ADM-1", Role.ADMIN, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        ApiException ex = assertThrows(ApiException.class, () -> service.updateStatus(1L, false, 1L));

        assertEquals("CANNOT_DEACTIVATE_SELF", ex.getCode());
    }

    @Test
    void lastActiveAdminCannotBeDeactivated() {
        User otherAdmin = new User("Second", "Admin", "second@example.com", "hash", "ADM-2", Role.ADMIN, true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(otherAdmin));
        when(userRepository.countByRoleAndActive(Role.ADMIN, true)).thenReturn(1L);

        ApiException ex = assertThrows(ApiException.class, () -> service.updateStatus(2L, false, 1L));

        assertEquals("LAST_ADMIN_REQUIRED", ex.getCode());
    }

    @Test
    void missingUserReturnsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> service.getById(99L));

        assertEquals("USER_NOT_FOUND", ex.getCode());
    }
}