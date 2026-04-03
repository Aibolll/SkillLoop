package com.example.skilop.repository;

import com.example.skilop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Добавь эту строчку:
    Optional<User> findByEmail(String email);
}