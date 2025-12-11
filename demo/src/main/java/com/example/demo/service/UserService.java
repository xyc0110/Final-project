package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // ✅ 获取所有用户
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ 注册用户
    public void registerUser(User user) throws Exception {
        Optional<User> existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser.isPresent()) {
            throw new Exception("用户名已存在");
        }

        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("customer");
        }

        userRepository.save(user);
    }

    // ✅ 登录验证（用户名 + 密码 + 角色）
    public boolean validateUser(String username, String password, String role) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.isPresent()
                && user.get().getPassword().equals(password)
                && user.get().getRole().equals(role);
    }

    // ✅ 根据用户名查找用户
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // ✅ 兼容 FeedbackController 调用
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    // ✅ 根据ID查找用户
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // ✅ 更新用户信息（含 realName、email 等）
    public User updateUser(Long id, User updatedUser) throws Exception {
        Optional<User> existingUserOpt = userRepository.findById(id);
        if (existingUserOpt.isEmpty()) {
            throw new Exception("用户不存在");
        }

        User existingUser = existingUserOpt.get();
        existingUser.setRealName(updatedUser.getRealName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());
        existingUser.setBirthday(updatedUser.getBirthday());
        existingUser.setPassword(updatedUser.getPassword());

        return userRepository.save(existingUser);
    }
}
