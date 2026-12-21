package com.hassan.ems.service;

import com.hassan.ems.dto.response.UserResponse;
import com.hassan.ems.entity.User;
import com.hassan.ems.enums.Role;
import com.hassan.ems.exception.BadRequestException;
import com.hassan.ems.exception.ResourceNotFoundException;
import com.hassan.ems.repository.UserRepository;
import com.hassan.ems.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse changeRole(Long id, Role role, AuthenticatedUser actor) {
        if (actor.getId().equals(id)) {
            throw new BadRequestException("You cannot change your own role");
        }
        User user = userRepository.findByEmail(
                        userRepository
                                .findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id)).getEmail())
                .orElseThrow();
        user.setRole(role);
        return AuthService.toResponse(AuthenticatedUser.from(user));
    }
}