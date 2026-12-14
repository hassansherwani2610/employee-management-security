package com.hassan.ems.dto.response;

import com.hassan.ems.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {

    private Long id;
    private String email;
    private Role role;
    private boolean enabled;
    private Long employeeId;
}