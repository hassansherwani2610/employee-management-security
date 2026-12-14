package com.hassan.ems.dto.request;

import com.hassan.ems.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;
}