package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:8081")
public class UserController {

    @Autowired
    private UserService userService;

    // ✅ 获取所有用户
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ✅ 新增接口：获取所有餐厅用户（role=restaurant）
    @GetMapping("/restaurants")
    public List<User> getAllRestaurants() {
        return userService.getAllUsers().stream()
                .filter(u -> "restaurant".equalsIgnoreCase(u.getRole()))
                .toList();
    }

    // ✅ 根据ID获取单个用户
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }
    }

    // ✅ 注册用户
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody User user) {
        try {
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("customer");
            }
            userService.registerUser(user);
            return ResponseEntity.ok(Map.of("message", "Registration successful"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    // ✅ 登录接口
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        String role = (user.getRole() == null || user.getRole().isEmpty()) ? "customer" : user.getRole();
        boolean valid = userService.validateUser(user.getUsername(), user.getPassword(), role);

        if (valid) {
            Optional<User> foundUser = userService.getUserByUsername(user.getUsername());
            if (foundUser.isPresent()) {
                User u = foundUser.get();
                return ResponseEntity.ok(Map.of(
                        "id", String.valueOf(u.getId()),
                        "username", u.getUsername(),
                        "role", u.getRole()
                ));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Incorrect username, password, or role"));
    }

    // ✅ 更新用户信息
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        try {
            User savedUser = userService.updateUser(id, updatedUser);
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
