package com.smart.healthcare.repository;

import com.smart.healthcare.entity.Role;
import com.smart.healthcare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public  interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
    long countByRole(Role role);
}
