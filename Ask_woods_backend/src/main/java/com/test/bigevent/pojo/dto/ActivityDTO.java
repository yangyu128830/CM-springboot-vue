package com.test.bigevent.pojo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;

@Data
@NoArgsConstructor
public class ActivityDTO {
    // 原有字段
    private Integer activityId;  // 添加活动ID字段
    private String title;
    private String description;
    private String organizerId;
    private Date activityTime;
    private String location;
    private Integer category;
    private Integer isHot;
    private String coverUrl;
    
    // 设置默认organizerId（临时解决方案）
    public String getOrganizerId() {
        return organizerId != null ? organizerId : "admin"; // 默认管理员ID
    }
    
    // 前端期望的字段
    private String startTime;  // 对应前端的startTime
    private String endTime;    // 对应前端的endTime
    private Integer maxParticipants;  // 对应前端的maxParticipants
    private Integer status;    // 对应前端的status
    
    // 设置默认值
    public Integer getCategory() {
        return category != null ? category : 1; // 默认分类为1
    }
    
    public Integer getIsHot() {
        return isHot != null ? isHot : 0; // 默认不是热门
    }
    
    // 为activity_time提供getter方法，返回startTime的值
    public Date getActivityTime() {
        return getStartTimeAsDate();
    }
    
    // 确保所有字段都有getter方法
    public Integer getActivityId() {
        return activityId;
    }
    
    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }
    
    // 类型转换方法
    public Date getStartTimeAsDate() {
        if (startTime == null || startTime.isEmpty()) {
            return null;
        }
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        } catch (Exception e) {
            return null;
        }
    }
    
    public Date getEndTimeAsDate() {
        if (endTime == null || endTime.isEmpty()) {
            return null;
        }
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        } catch (Exception e) {
            return null;
        }
    }
}