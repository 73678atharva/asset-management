package com.assetmanagement.user.service;

import com.assetmanagement.user.dto.request.AdminUpdateUserRequest;
import com.assetmanagement.user.dto.request.RegisterUserRequest;
import com.assetmanagement.user.dto.response.PageResponse;
import com.assetmanagement.user.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse register(RegisterUserRequest request);

    UserResponse getById(Long id);

    PageResponse<UserResponse> list(Pageable pageable);

    UserResponse update(Long id, AdminUpdateUserRequest request);

    UserResponse updateStatus(Long id, boolean active, Long actingAdminId);
}