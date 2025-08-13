package com.fitnessapp.model;

import java.util.*;
// 实体类
// 表示锻炼动作库
public class ExerciseLibrary {

    private static final Map<String, List<ExerciseItem>> library = new LinkedHashMap<>();

    static {
        library.put("胸部", Arrays.asList(
            new ExerciseItem(1L, "平板杠铃卧推"),
            new ExerciseItem(2L, "上斜哑铃卧推"),
            new ExerciseItem(3L, "下斜杠铃卧推"),
            new ExerciseItem(4L, "哑铃飞鸟"),
            new ExerciseItem(5L, "器械夹胸")
        ));
        library.put("背部", Arrays.asList(
            new ExerciseItem(6L, "引体向上"),
            new ExerciseItem(7L, "杠铃划船"),
            new ExerciseItem(8L, "哑铃划船"),
            new ExerciseItem(9L, "坐姿划船"),
            new ExerciseItem(10L, "高位下拉")
        ));
        library.put("肩部", Arrays.asList(
            new ExerciseItem(11L, "哑铃推肩"),
            new ExerciseItem(12L, "侧平举"),
            new ExerciseItem(13L, "前平举"),
            new ExerciseItem(14L, "俯身飞鸟"),
            new ExerciseItem(15L, "耸肩")
        ));
        library.put("腿部", Arrays.asList(
            new ExerciseItem(16L, "杠铃深蹲"),
            new ExerciseItem(17L, "腿举"),
            new ExerciseItem(18L, "腿弯举"),
            new ExerciseItem(19L, "腿伸展"),
            new ExerciseItem(20L, "硬拉")
        ));
        library.put("手臂", Arrays.asList(
            new ExerciseItem(21L, "杠铃弯举"),
            new ExerciseItem(22L, "哑铃弯举"),
            new ExerciseItem(23L, "窄距卧推"),
            new ExerciseItem(24L, "绳索下拉"),
            new ExerciseItem(25L, "锤式弯举")
        ));
    }

    public static Map<String, List<ExerciseItem>> getLibrary() {
        return library;
    }

    public static List<ExerciseItem> getByCategory(String category) {
        return library.getOrDefault(category, Collections.emptyList());
    }

    public static class ExerciseItem {
        private Long id;
        private String name;

        public ExerciseItem(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }
}