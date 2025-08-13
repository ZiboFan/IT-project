package com.fitnessapp.controller;

import com.fitnessapp.model.User;
import com.fitnessapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

//控制器类
//处理用户注册和登录请求
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;// 用户仓库，用于访问用户数据

    // 注册请求的数据传输对象
    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String nickname;
        private Integer age;
        private String gender;
        private Double height;
        private Double weight;

        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }

        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }

        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }

        public Double getHeight() { return height; }
        public void setHeight(Double height) { this.height = height; }

        public Double getWeight() { return weight; }
        public void setWeight(Double weight) { this.weight = weight; }
    }

    @PostMapping("/register")// 注册用户
    public ResponseEntity<String> registerUser(@RequestBody RegisterRequest request) {
        try {
            // 验证必填字段
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("密码不能为空");
            }
            if (request.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body("密码长度至少6位");
            }

            // 检查用户名是否已存在
            if (userRepository.findByUsername(request.getUsername()) != null) {
                return ResponseEntity.badRequest().body("用户名已存在");
            }

            // 创建新用户
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(request.getPassword());
            user.setEmail(request.getEmail());
            user.setNickname(request.getNickname());
            user.setAge(request.getAge());
            user.setGender(request.getGender());
            user.setHeight(request.getHeight());
            user.setWeight(request.getWeight());
            user.setCreatedAt(LocalDateTime.now());
            user.setLastLoginAt(LocalDateTime.now());

            // 保存用户到数据库
            userRepository.save(user);
            return ResponseEntity.ok("注册成功");
            
        } catch (Exception e) {
            System.err.println("注册失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("注册失败: " + e.getMessage());
        }
    }

    @PostMapping("/login")//登录用户
    public ResponseEntity<String> loginUser(@RequestBody User user) {
        try {
            User existingUser = userRepository.findByUsername(user.getUsername());
            if (existingUser == null || !existingUser.getPassword().equals(user.getPassword())) {
                return ResponseEntity.badRequest().body("用户名或密码错误");
            }
            // 更新最后登录时间
            existingUser.setLastLoginAt(LocalDateTime.now());
            userRepository.save(existingUser);
            return ResponseEntity.ok("登录成功");
        } catch (Exception e) {
            System.err.println("登录失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("登录失败: " + e.getMessage());
        }
    }
}