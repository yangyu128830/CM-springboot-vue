package com.test.bigevent.constants;

import java.util.Map;

/**
 * 报修相关常量
 */
public class RepairConstants {

    /**
     * 报修状态
     */
    public static final class Status {
        public static final int PENDING = 1;      // 待处理
        public static final int PROCESSING = 2;   // 处理中
        public static final int RESOLVED = 3;     // 已解决
        public static final int CLOSED = 4;       // 已关闭

        public static final Map<Integer, String> STATUS_MAP = Map.of(
                PENDING, "待处理",
                PROCESSING, "处理中",
                RESOLVED, "已解决",
                CLOSED, "已关闭"
        );
    }

    /**
     * 设备类型
     */
    public static final class DeviceType {
        public static final String ELEVATOR = "elevator";     // 电梯
        public static final String LIGHTING = "lighting";     // 公共照明
        public static final String WATER = "water";          // 供水设备
        public static final String POWER = "power";          // 供电设备
        public static final String DOOR = "door";            // 门禁系统
        public static final String OTHER = "other";          // 其他设备

        public static final Map<String, String> DEVICE_TYPE_MAP = Map.of(
                ELEVATOR, "电梯",
                LIGHTING, "公共照明",
                WATER, "供水设备",
                POWER, "供电设备",
                DOOR, "门禁系统",
                OTHER, "其他设备"
        );
    }

    /**
     * 紧急程度
     */
    public static final class UrgencyLevel {
        public static final String GENERAL = "general";      // 一般
        public static final String URGENT = "urgent";        // 紧急
        public static final String IMMEDIATE = "immediate";  // 立即处理

        public static final Map<String, String> URGENCY_MAP = Map.of(
                GENERAL, "一般（24-48小时处理）",
                URGENT, "紧急（4-12小时处理）",
                IMMEDIATE, "立即处理（1-2小时）"
        );
    }

    /**
     * 文件上传相关常量
     */
    public static final class Upload {
        public static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
        public static final int MAX_FILES_COUNT = 5; // 最大文件数量
        public static final String UPLOAD_DIR = "uploads/repairs/";
    }
}
