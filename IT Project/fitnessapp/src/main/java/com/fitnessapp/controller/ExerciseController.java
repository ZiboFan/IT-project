package com.fitnessapp.controller;

import com.fitnessapp.model.Exercise;
import com.fitnessapp.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//控制器类
//处理锻炼相关请求
@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    @Autowired
    private ExerciseRepository exerciseRepository;// 锻炼仓库，用于访问锻炼数据


    // 获取所有锻炼数据
    @GetMapping
    public List<Exercise> getAll() {
        return exerciseRepository.findAll();
    }
}