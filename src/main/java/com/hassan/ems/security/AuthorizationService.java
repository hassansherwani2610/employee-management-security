package com.hassan.ems.security;

import com.hassan.ems.repository.LeaveRequestRepository;
import com.hassan.ems.enums.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("authz")
public class AuthorizationService {

    private final LeaveRequestRepository leaveRequestRepository;

    public AuthorizationService(LeaveRequestRepository leaveRequestRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
    }

    public AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        throw new AccessDeniedException("Not authenticated");
    }

    public boolean isHrOrAdmin() {
        Role role = currentUser().getRole();
        return role == Role.ADMIN || role == Role.HR;
    }

    public boolean isSelf(Long employeeId) {
        Long own = currentUser().getEmployeeId();
        return own != null && own.equals(employeeId);
    }

    public boolean canAccessLeave(Long leaveId) {
        if (isHrOrAdmin()) {
            return true;
        }
        return leaveRequestRepository.findEmployeeIdById(leaveId).map(this::isSelf).orElse(false);
    }

    public Long scopeToOwnEmployee(Long requestedEmployeeId) {
        if (isHrOrAdmin()) {
            return requestedEmployeeId;
        }
        Long own = currentUser().getEmployeeId();
        if (own == null || (requestedEmployeeId != null && !requestedEmployeeId.equals(own))) {
            throw new AccessDeniedException("You can only access your own leave requests");
        }
        return own;
    }
}