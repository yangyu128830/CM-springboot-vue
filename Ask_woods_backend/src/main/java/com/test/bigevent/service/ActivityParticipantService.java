package com.test.bigevent.service;

import com.test.bigevent.pojo.dto.ActivityParticipantDTO;

public interface ActivityParticipantService{
    boolean enrollActivity(ActivityParticipantDTO dto);
    boolean cancelEnrollment(Integer activityId, String userId);
    boolean confirmParticipant(Integer activityId, String userId);
}