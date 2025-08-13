package com.fitnessapp.repository;

import com.fitnessapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
// 仓库接口
// 用于访问用户数据
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
