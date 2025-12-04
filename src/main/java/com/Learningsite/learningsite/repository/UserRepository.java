package com.Learningsite.learningsite.repository;

import com.Learningsite.learningsite.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    // Find user by email (for login and JWT)
    Optional<UserEntity> findByEmail(String email);

    // Check duplicate email during signup
    boolean existsByEmail(String email);

    // Check duplicate username during signup
    boolean existsByName(String name);
}
