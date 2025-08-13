package com.fitnessapp.repository;

import com.fitnessapp.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
// 仓库接口
// 用于访问锻炼数据
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
}
