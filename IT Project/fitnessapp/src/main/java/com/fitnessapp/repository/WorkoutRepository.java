package com.fitnessapp.repository;

import com.fitnessapp.model.Workout;
import com.fitnessapp.model.Exercise;
import com.fitnessapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
// 仓库接口
public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    List<Workout> findByUsernameAndExerciseOrderByWeightDesc(String username, Exercise exercise);
    List<Workout> findByUsernameOrderByTimestampDesc(String username);
    
    // 根据用户和部位查询最常用的动作（当前用户）
    @Query("SELECT w.exercise, COUNT(w) as count FROM Workout w " +
           "WHERE w.username = :username AND w.exercise.category = :category " +
           "GROUP BY w.exercise ORDER BY count DESC")
    List<Object[]> findMostUsedExercisesByCategory(@Param("username") String username, @Param("category") String category);

    // 根据部位查询全站热门动作（不区分用户）
    @Query("SELECT w.exercise, COUNT(w) as count FROM Workout w " +
           "WHERE w.exercise.category = :category " +
           "GROUP BY w.exercise ORDER BY count DESC")
    List<Object[]> findGlobalPopularExercisesByCategory(@Param("category") String category);

    // 根据部位查询除指定用户外的热门动作
    @Query("SELECT w.exercise, COUNT(w) as count FROM Workout w " +
           "WHERE w.exercise.category = :category AND w.username <> :username " +
           "GROUP BY w.exercise ORDER BY count DESC")
    List<Object[]> findPopularExercisesByCategoryExcludingUser(@Param("category") String category, @Param("username") String username);
    
    // 根据用户查询所有训练记录，按时间倒序
    List<Workout> findByUserOrderByTimestampDesc(User user);
    
    // 根据用户和动作查询训练记录
    List<Workout> findByUserAndExerciseOrderByWeightDesc(User user, Exercise exercise);
}
