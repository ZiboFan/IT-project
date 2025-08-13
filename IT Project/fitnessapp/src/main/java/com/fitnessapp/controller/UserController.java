package com.fitnessapp.controller;

import com.fitnessapp.model.User;
import com.fitnessapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // 初始化用户（已禁用自动创建，提示通过注册接口创建）
    @PostMapping("/{username}/init")
    public ResponseEntity<String> initUser(@PathVariable String username) {
        User existingUser = userRepository.findByUsername(username);
        if (existingUser != null) {
            return ResponseEntity.ok("用户已存在");
        }
        return ResponseEntity.status(400).body("请通过注册接口创建账户：/api/auth/register");
    }

    // 获取所有用户
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 根据用户名获取用户
    @GetMapping("/{username}")
    public User getUserByUsername(@PathVariable String username) {
        return userRepository.findByUsername(username);
    }

    // 更新用户最后登录时间
    @PutMapping("/{username}/last-login")
    public String updateLastLogin(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user != null) {
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
            return "Last login time updated successfully";
        }
        return "User not found";
    }

    // 获取用户统计信息
    @GetMapping("/{username}/stats")
    public Object getUserStats(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return "User not found";
        }
        
        // 这里可以添加更多用户统计信息的逻辑
        record Stats(String username, String nickname, LocalDateTime createdAt, LocalDateTime lastLoginAt) {}
        return new Stats(user.getUsername(), user.getNickname(), user.getCreatedAt(), user.getLastLoginAt());
    }

    // 更新用户个人信息（用户必须已存在）
    @PutMapping("/{username}/profile")
    public ResponseEntity<String> updateProfile(@PathVariable String username, @RequestBody User profileData) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body("用户不存在，请先注册");
        }

        // 更新个人信息
        if (profileData.getNickname() != null) {
            user.setNickname(profileData.getNickname());
        }
        if (profileData.getEmail() != null) {
            user.setEmail(profileData.getEmail());
        }
        if (profileData.getHeight() != null) {
            user.setHeight(profileData.getHeight());
        }
        if (profileData.getWeight() != null) {
            user.setWeight(profileData.getWeight());
        }
        if (profileData.getAge() != null) {
            user.setAge(profileData.getAge());
        }
        if (profileData.getGender() != null) {
            user.setGender(profileData.getGender());
        }

        userRepository.save(user);
        return ResponseEntity.ok("个人信息更新成功");
    }

    // 获取用户完整信息（包括健康数据，用户必须已存在）
    @GetMapping("/{username}/profile")
    public ResponseEntity<Object> getProfile(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body("用户不存在，请先注册");
        }

        // 使用record返回干净的DTO，避免匿名类字段未使用告警
        record ProfileDTO(
            String username,
            String nickname,
            String email,
            Double height,
            Double weight,
            Integer age,
            String gender,
            Double bmi,
            String bmiCategory,
            Double bmr,
            LocalDateTime createdAt,
            LocalDateTime lastLoginAt
        ) {}

        ProfileDTO dto = new ProfileDTO(
            user.getUsername(),
            user.getNickname(),
            user.getEmail(),
            user.getHeight(),
            user.getWeight(),
            user.getAge(),
            user.getGender(),
            user.getBMI(),
            user.getBMICategory(),
            user.getBMR(),
            user.getCreatedAt(),
            user.getLastLoginAt()
        );
        return ResponseEntity.ok(dto);
    }
} 