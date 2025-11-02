package com.test.bigevent.pojo.dto;

import lombok.Data;

/**
 * 设备报修DTO
 */
@Data
public class RepairFeedbackDTO {
    /**
     * 设备类型
     */
    private String type;

    /**
     * 故障位置
     */
    private String location;

    /**
     * 故障描述
     */
    private String description;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系方式
     */
    private String contact;

    /**
     * 紧急程度：general-一般，urgent-紧急，immediate-立即处理
     */
    private String urgency;
}
