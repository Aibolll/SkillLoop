package com.example.skilop.service;

import com.example.skilop.dto.UserRegisterDto;
import com.example.skilop.entity.User;
import com.example.skilop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User login(String email, String password) {
        // На всякий случай чистим и на бэкенде
        String cleanEmail = email.trim().toLowerCase();
        String cleanPassword = password.trim();

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new RuntimeException("Почта '" + cleanEmail + "' не зарегистрирована в системе!"));

        // Сравниваем пароли
        if (!user.getPassword().equals(cleanPassword)) {
            throw new RuntimeException("Неверный пароль для почты " + cleanEmail);
        }

        return user;
    }

    // Регистрация
    public User register(User newUser) {
        if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
            throw new RuntimeException("Этот Email уже зарегистрирован");
        }

        // ЖЕСТКО УСТАНАВЛИВАЕМ ЗНАЧЕНИЯ ПО УМОЛЧАНИЮ
        newUser.setBalance(100); // Бонус за регу
        newUser.setRating(0.0);  // Начальный рейтинг (чтобы не было null)

        return userRepository.save(newUser);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}