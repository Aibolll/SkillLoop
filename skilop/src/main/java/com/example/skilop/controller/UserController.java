package com.example.skilop.controller;

import com.example.skilop.dto.UserRegisterDto;
import com.example.skilop.entity.User;
import com.example.skilop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*") // Разрешаем запросы с любых портов (от фронтенда)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody User loginData) {
        try {
            User user = userService.login(loginData.getEmail(), loginData.getPassword());
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build(); // Возвращаем ошибку, если пароль неверный
        }
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody User newUser) {
        try {
            return ResponseEntity.ok(userService.register(newUser));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Получить профиль пользователя по ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }
}