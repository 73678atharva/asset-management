package com.assetmanagement.user.repository;

import com.assetmanagement.user.entity.User;
import com.assetmanagement.user.Enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findsUserByEmail() {
        userRepository.saveAndFlush(newUser("ada@example.com", "EMP-00000001", Role.EMPLOYEE, true));

        assertThat(userRepository.findByEmail("ada@example.com")).isPresent();
    }

    @Test
    void databaseRejectsDuplicateEmailEvenIfApplicationCheckIsBypassed() {
        userRepository.saveAndFlush(newUser("dup@example.com", "EMP-00000001", Role.EMPLOYEE, true));

        assertThrows(DataIntegrityViolationException.class, () ->
                userRepository.saveAndFlush(newUser("dup@example.com", "EMP-00000002", Role.EMPLOYEE, true)));
    }

    @Test
    void countsOnlyActiveAdmins() {
        userRepository.saveAndFlush(newUser("admin1@example.com", "ADM-00000001", Role.ADMIN, true));
        userRepository.saveAndFlush(newUser("admin2@example.com", "ADM-00000002", Role.ADMIN, false));

        assertEquals(1L, userRepository.countByRoleAndActive(Role.ADMIN, true));
    }

    private User newUser(String email, String code, Role role, boolean active) {
        return new User("Test", "User", email, "$2a$hash", code, role, active);
    }
}