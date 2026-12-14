package com.hassan.ems.dto.response;

import com.hassan.ems.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private long expiresInSeconds;
    private String email;
    private Role role;
    private Long employeeId;
}