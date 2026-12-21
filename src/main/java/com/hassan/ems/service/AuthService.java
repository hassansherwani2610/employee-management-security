
package com.hassan.ems.service;

import com.hassan.ems.dto.request.LoginRequest;
import com.hassan.ems.dto.request.RegisterRequest;
import com.hassan.ems.dto.response.AuthResponse;
import com.hassan.ems.dto.response.UserResponse;
import com.hassan.ems.security.AuthenticatedUser;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    static UserResponse toResponse(AuthenticatedUser user) {
        UserResponse userResponse = new UserResponse();

        userResponse.setId(user.getId());
        userResponse.setEmail(user.getEmail());
        userResponse.setRole(user.getRole());
        userResponse.setEnabled(user.isEnabled());
        userResponse.setEmployeeId(user.getEmployeeId());

        return userResponse;
    }
}
