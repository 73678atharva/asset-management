package com.assetmanagement.user.service.impl;

import com.assetmanagement.user.dto.request.AdminUpdateUserRequest;
import com.assetmanagement.user.dto.request.RegisterUserRequest;
import com.assetmanagement.user.dto.response.PageResponse;
import com.assetmanagement.user.dto.response.UserResponse;
import com.assetmanagement.user.entity.User;
import com.assetmanagement.user.Enums.Role;
import com.assetmanagement.user.exception.ApiException;
import com.assetmanagement.user.mapper.UserMapper;
import com.assetmanagement.user.repository.UserRepository;
import com.assetmanagement.user.service.UserService;
import com.assetmanagement.user.util.UserIdentifiers;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final String EMPLOYEE_PREFIX = "EMP";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper mapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterUserRequest request) {
        String email = UserIdentifiers.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw ApiException.conflict("EMAIL_ALREADY_REGISTERED", "An account with this email already exists");
        }

        // The role is never read from the request. Public registration always creates an EMPLOYEE.
        User user = new User(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                newUniqueEmployeeCode(),
                Role.EMPLOYEE,
                true);

        return mapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse getById(Long id) {
        return mapper.toResponse(findEntity(id));
    }

    @Override
    public PageResponse<UserResponse> list(Pageable pageable) {
        return PageResponse.of(userRepository.findAll(pageable).map(mapper::toResponse));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, AdminUpdateUserRequest request) {
        User user = findEntity(id);
        String email = UserIdentifiers.normalizeEmail(request.email());

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw ApiException.conflict("EMAIL_ALREADY_REGISTERED", "An account with this email already exists");
        }

        boolean demotingActiveAdmin = user.getRole() == Role.ADMIN
                && user.isActive()
                && request.role() != Role.ADMIN;
        if (demotingActiveAdmin && countActiveAdmins() <= 1) {
            throw ApiException.conflict("LAST_ADMIN_REQUIRED", "At least one active ADMIN must remain");
        }

        user.update(request.firstName().trim(), request.lastName().trim(), email, request.role());
        return mapper.toResponse(userRepository.saveAndFlush(user));
    }

    @Override
    @Transactional
    public UserResponse updateStatus(Long id, boolean active, Long actingAdminId) {
        User user = findEntity(id);

        if (!active) {
            if (id.equals(actingAdminId)) {
                throw ApiException.conflict("CANNOT_DEACTIVATE_SELF",
                        "Administrators cannot deactivate their own account");
            }
            if (user.getRole() == Role.ADMIN && user.isActive() && countActiveAdmins() <= 1) {
                throw ApiException.conflict("LAST_ADMIN_REQUIRED", "At least one active ADMIN must remain");
            }
        }

        user.changeActive(active);
        return mapper.toResponse(userRepository.saveAndFlush(user));
    }

    private User findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User " + id + " was not found"));
    }

    private long countActiveAdmins() {
        return userRepository.countByRoleAndActive(Role.ADMIN, true);
    }

    private String newUniqueEmployeeCode() {
        String code;
        do {
            code = UserIdentifiers.newEmployeeCode(EMPLOYEE_PREFIX);
        } while (userRepository.existsByEmployeeCode(code));
        return code;
    }
}