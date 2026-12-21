package com.hassan.ems.dto.response;

import com.hassan.ems.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private long expiresInSeconds;
    private String email;
    private Role role;
    private Long employeeId;
}