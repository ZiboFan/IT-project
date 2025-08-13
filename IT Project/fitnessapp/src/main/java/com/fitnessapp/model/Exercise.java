package com.fitnessapp.model;

import jakarta.persistence.*;
// 实体类
// 表示锻炼动作
@Entity
public class Exercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // 动作名称
    private String category; // 动作分类（如 chest, back, shoulder）

    // 无参构造函数（JPA 必须）
    public Exercise() {
    }

    // 全参构造函数
    public Exercise(Long id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}