package com.test.bigevent.pojo.dto;

import lombok.Data;

@Data
public class ActivityParticipantDTO {
    private Integer activityId;
    private String userId;
    private Byte status;
}
