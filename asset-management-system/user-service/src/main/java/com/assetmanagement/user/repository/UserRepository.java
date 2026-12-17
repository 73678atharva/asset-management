package com.assetmanagement.user.repository;

import com.assetmanagement.user.Enums.Role;
import com.assetmanagement.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /** Used on update: is this email taken by a different user? */
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByRole(Role role);

    long countByRoleAndActive(Role role, boolean active);
}
