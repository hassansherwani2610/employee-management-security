package com.hassan.ems.service.impl;

import com.hassan.ems.dto.request.LoginRequest;
import com.hassan.ems.dto.request.RegisterRequest;
import com.hassan.ems.dto.response.AuthResponse;
import com.hassan.ems.dto.response.UserResponse;
import com.hassan.ems.entity.Employee;
import com.hassan.ems.entity.User;
import com.hassan.ems.enums.EmploymentStatus;
import com.hassan.ems.enums.Role;
import com.hassan.ems.exception.BadRequestException;
import com.hassan.ems.exception.DuplicateResourceException;
import com.hassan.ems.exception.ResourceNotFoundException;
import com.hassan.ems.repository.EmployeeRepository;
import com.hassan.ems.repository.UserRepository;
import com.hassan.ems.security.AuthenticatedUser;
import com.hassan.ems.security.JwtService;
import com.hassan.ems.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository, EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with email '%s' already exists".formatted(email));
        }

        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No employee record found for email: " + email));

        if (employee.getStatus() == EmploymentStatus.TERMINATED) {
            throw new BadRequestException("Terminated employees cannot create an account");
        }

        User saved = userRepository.save(User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.EMPLOYEE)
                .enabled(true)
                .employee(employee)
                .build());

        log.info("User registered: id={}, employeeId={}", saved.getId(), employee.getId());
        return toResponse(AuthenticatedUser.from(saved));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(normalizeEmail(request.getEmail()), request.getPassword()));

        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        log.info("User logged in: id={}", user.getId());

        return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.expiresInSeconds(), user.getEmail(), user.getRole(), user.getEmployeeId());
    }

    public static UserResponse toResponse(AuthenticatedUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole(), user.isEnabled(), user.getEmployeeId());
    }
}