package com.hassan.ems.repository;

import com.hassan.ems.entity.User;
import com.hassan.ems.enums.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "employee")
    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = "employee")
    @Override
    Optional<User> findById(Long id);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    void deleteByEmployeeId(Long employeeId);
}
