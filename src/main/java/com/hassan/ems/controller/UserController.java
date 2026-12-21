package com.hassan.ems.controller;

import com.hassan.ems.dto.request.ChangeRoleRequest;
import com.hassan.ems.dto.response.ApiResponse;
import com.hassan.ems.dto.response.UserResponse;
import com.hassan.ems.security.AuthenticatedUser;
import com.hassan.ems.service.impl.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User administration")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change a user's role (ADMIN only)")
    public ResponseEntity<ApiResponse<UserResponse>> changeRole(@PathVariable Long id, @Valid @RequestBody ChangeRoleRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.success("Role updated successfully",
                userService.changeRole(id, request.getRole(), actor)));
    }
}