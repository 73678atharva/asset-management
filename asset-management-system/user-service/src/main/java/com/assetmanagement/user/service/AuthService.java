package com.assetmanagement.user.service;

import com.assetmanagement.user.dto.request.LoginRequest;
import com.assetmanagement.user.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}