package com.fitnessapp.controller;

import com.fitnessapp.model.Workout;
import com.fitnessapp.model.Exercise;
import com.fitnessapp.model.User;
import com.fitnessapp.model.WorkoutSessionRequest;
import com.fitnessapp.model.WorkoutSession;
import com.fitnessapp.repository.ExerciseRepository;
import com.fitnessapp.repository.WorkoutRepository;
import com.fitnessapp.repository.WorkoutSessionRepository;
import com.fitnessapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
//控制器类
//处理锻炼记录相关请求
@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    @Autowired
    private WorkoutRepository workoutRepository;// 锻炼记录仓库，用于访问锻炼记录数据

    @Autowired
    private ExerciseRepository exerciseRepository;// 锻炼仓库，用于访问锻炼数据
    
    @Autowired
    private UserRepository userRepository;// 用户仓库，用于访问用户数据

    @Autowired
    private WorkoutSessionRepository workoutSessionRepository; // 训练会话仓库

    // 测试数据库连接
    @GetMapping("/test")
    public ResponseEntity<String> testConnection() {
        try {
            long exerciseCount = exerciseRepository.count();
            long userCount = userRepository.count();
            long workoutCount = workoutRepository.count();
            
            return ResponseEntity.ok(String.format("数据库连接正常！Exercise: %d, User: %d, Workout: %d", 
                exerciseCount, userCount, workoutCount));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("数据库连接失败: " + e.getMessage());
        }
    }

    @PostMapping("/log")// 记录锻炼
    public ResponseEntity<?> logWorkout(@RequestParam String username,
                               @RequestParam Long exerciseId,
                               @RequestParam double weight,
                               @RequestParam int reps,
                               @RequestParam(required = false, defaultValue = "0") int restSeconds) {
        try {
            System.out.println("收到训练记录请求: username=" + username + ", exerciseId=" + exerciseId + ", weight=" + weight + ", reps=" + reps);
            
            Optional<Exercise> exerciseOpt = exerciseRepository.findById(exerciseId);
            if (exerciseOpt.isEmpty()) {
                System.out.println("Exercise不存在: " + exerciseId);
                return ResponseEntity.badRequest().body("训练动作不存在，请先初始化动作库");
            }

            Exercise exercise = exerciseOpt.get();
            System.out.println("找到Exercise: " + exercise.getName());
            
            List<Workout> history = workoutRepository.findByUsernameAndExerciseOrderByWeightDesc(username, exercise);
            boolean isPR = history.isEmpty() || weight > history.get(0).getWeight();

            // 查找已注册用户（不再隐式创建）
            User user = userRepository.findByUsername(username);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在，请先注册");
            }

            Workout workout = new Workout();
            workout.setUsername(username);
            workout.setUser(user);
            workout.setExercise(exercise);
            workout.setWeight(weight);
            workout.setReps(reps);
            workout.setTimestamp(LocalDateTime.now());
            workout.setPersonalRecord(isPR);
            workout.setRestSeconds(restSeconds);
            workout.setDuration(0); // 设置默认训练时长为0秒

            System.out.println("准备保存Workout: " + workout.toString());
            Workout savedWorkout = workoutRepository.save(workout);
            System.out.println("训练记录保存成功: " + savedWorkout.getId());
            return ResponseEntity.ok(savedWorkout);
            
        } catch (Exception e) {
            System.err.println("保存训练记录时出错: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("记录失败: " + e.getMessage());
        }
    }

    // 初始化测试数据
    @PostMapping("/init-test-data")
    public String initTestData() {
        String username = "testuser";
        
        // 确保用户存在
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = new User(username, "testpass");
            user.setNickname("测试用户");
            user.setHeight(175.0);
            user.setWeight(70.0);
            user.setAge(25);
            user.setGender("男");
            userRepository.save(user);
        }
        
        // 获取一些练习
        List<Exercise> exercises = exerciseRepository.findAll();
        if (exercises.isEmpty()) {
            return "No exercises found. Please initialize exercises first.";
        }

        // 创建过去30天的测试数据
        LocalDateTime now = LocalDateTime.now();
        Random random = new Random();
        
        for (int day = 0; day < 30; day++) {
            LocalDateTime date = now.minusDays(day);
            
            // 每天1-3个训练记录
            int dailyWorkouts = random.nextInt(3) + 1;
            
            for (int i = 0; i < dailyWorkouts; i++) {
                Exercise exercise = exercises.get(random.nextInt(exercises.size()));
                double weight = 50 + random.nextInt(50); // 50-100kg
                int reps = 5 + random.nextInt(10); // 5-15次
                
                // 检查是否为PR
                List<Workout> history = workoutRepository.findByUsernameAndExerciseOrderByWeightDesc(username, exercise);
                boolean isPR = history.isEmpty() || weight > history.get(0).getWeight();
                
                Workout workout = new Workout();
                workout.setUsername(username);
                workout.setUser(user);
                workout.setExercise(exercise);
                workout.setWeight(weight);
                workout.setReps(reps);
                workout.setTimestamp(date);
                workout.setPersonalRecord(isPR);
                workout.setRestSeconds(90);
                workout.setDuration(0); // 设置默认训练时长为0秒
                
                workoutRepository.save(workout);
            }
        }
        
        return "Test data initialized successfully!";
    }
    // 获取用户的锻炼记录历史
    @GetMapping("/history")
    public List<Workout> getUserHistory(@RequestParam String username, @RequestParam(required = false) Long exerciseId) {
        if (exerciseId != null) {
            Exercise exercise = exerciseRepository.findById(exerciseId).orElseThrow();
            return workoutRepository.findByUsernameAndExerciseOrderByWeightDesc(username, exercise);
        } else {
            // 获取用户的所有训练记录，按时间倒序排列
            return workoutRepository.findByUsernameOrderByTimestampDesc(username);
        }
    }

    // 获取用户最常用的动作
    @GetMapping("/most-used")
    public List<Exercise> getMostUsedExercises(@RequestParam String username, @RequestParam String category) {
        List<Object[]> results = workoutRepository.findMostUsedExercisesByCategory(username, category);
        return results.stream()
                .map(result -> (Exercise) result[0])
                .toList();
    }

    // 保存训练会话（完成训练后落库）
    @PostMapping("/session")
    public ResponseEntity<String> saveWorkoutSession(@RequestBody WorkoutSessionRequest request) {
        try {
            String username = request.getUsername();
            if (username == null || username.isBlank()) {
                return ResponseEntity.badRequest().body("用户名不能为空");
            }

            User user = userRepository.findByUsername(username);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在，请先注册");
            }

            WorkoutSession session = new WorkoutSession();
            session.setUser(user);
            session.setUsername(username);
            session.setDurationText(request.getDuration());

            // 将duration文本尝试转换为秒（格式可能为 HH:MM:SS 或 MM:SS）
            Integer durationSeconds = null;
            try {
                String[] parts = request.getDuration() != null ? request.getDuration().split(":") : new String[0];
                if (parts.length == 3) {
                    durationSeconds = Integer.parseInt(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60 + Integer.parseInt(parts[2]);
                } else if (parts.length == 2) {
                    durationSeconds = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
                }
            } catch (Exception ignore) {}
            session.setDurationSeconds(durationSeconds);

            session.setTotalSets(request.getTotalSets());
            session.setTotalVolume(request.getTotalVolume());
            session.setTotalReps(request.getTotalReps());
            session.setPrCount(request.getPrCount());

            if (request.getStartTime() > 0) {
                session.setStartTime(java.time.LocalDateTime.ofEpochSecond(request.getStartTime() / 1000, 0, java.time.ZoneOffset.UTC));
            }
            if (request.getEndTime() > 0) {
                session.setEndTime(java.time.LocalDateTime.ofEpochSecond(request.getEndTime() / 1000, 0, java.time.ZoneOffset.UTC));
            }
            session.setCreatedAt(java.time.LocalDateTime.now());

            workoutSessionRepository.save(session);
            return ResponseEntity.ok("训练会话保存成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("保存训练会话失败: " + e.getMessage());
        }
    }

    // 获取全站热门动作（按部位）
    @GetMapping("/popular")
    public List<Exercise> getGlobalPopularExercises(@RequestParam String category) {
        List<Object[]> results = workoutRepository.findGlobalPopularExercisesByCategory(category);
        return results.stream().map(r -> (Exercise) r[0]).toList();
    }

    // 获取热门动作（按部位，排除当前用户）
    @GetMapping("/popular-exclude-self")
    public List<Exercise> getPopularExercisesExcludeSelf(@RequestParam String category, @RequestParam String username) {
        List<Object[]> results = workoutRepository.findPopularExercisesByCategoryExcludingUser(category, username);
        return results.stream().map(r -> (Exercise) r[0]).toList();
    }
}