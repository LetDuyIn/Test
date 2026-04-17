package com.example.backend.repository;

import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailStudent(String emailStudent);

    Optional<User> findByStudentCode(String studentCode);

    Optional<User> findByVerificationToken(String verificationToken);

    boolean existsByEmailStudent(String emailStudent);

    boolean existsByStudentCode(String studentCode);

    Optional<User> findByResetPasswordToken(String resetPasswordToken);
}
