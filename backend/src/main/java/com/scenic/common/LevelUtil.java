package com.scenic.common;

/**
 * 拥挤等级计算工具：
 * 人数 < 拥挤阈值       -> NORMAL（正常）
 * 拥挤阈值 <= 人数 < 超载阈值 -> CROWDED（拥挤）
 * 人数 >= 超载阈值      -> OVERLOAD（超载）
 */
public class LevelUtil {

    public static final String NORMAL = "NORMAL";
    public static final String CROWDED = "CROWDED";
    public static final String OVERLOAD = "OVERLOAD";

    public static String compute(int count, int crowdThreshold, int overloadThreshold) {
        if (count >= overloadThreshold) {
            return OVERLOAD;
        }
        if (count >= crowdThreshold) {
            return CROWDED;
        }
        return NORMAL;
    }

    public static int thresholdOf(String level, int crowdThreshold, int overloadThreshold) {
        return OVERLOAD.equals(level) ? overloadThreshold : crowdThreshold;
    }
}
