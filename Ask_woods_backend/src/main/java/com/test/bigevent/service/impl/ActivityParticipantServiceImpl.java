package com.test.bigevent.service.impl;

import com.test.bigevent.mapper.ActivityParticipantMapper;
import com.test.bigevent.pojo.dto.ActivityParticipantDTO;
import com.test.bigevent.pojo.entity.ActivityParticipant;
import com.test.bigevent.service.ActivityParticipantService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class ActivityParticipantServiceImpl implements ActivityParticipantService {
    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    @Override
    public boolean enrollActivity(ActivityParticipantDTO dto) {
        System.out.println("=== ActivityParticipantServiceImpl.enrollActivity ===");
        System.out.println("DTO参数: activityId=" + dto.getActivityId() + ", userId=" + dto.getUserId());

        // 已报名则直接返回成功，保证幂等
        boolean alreadyEnrolled = activityParticipantMapper.isUserEnrolled(dto.getActivityId(), dto.getUserId());
        System.out.println("检查是否已报名: " + alreadyEnrolled);
        if (alreadyEnrolled) {
            System.out.println("用户已报名，返回成功");
            return true;
        }

        ActivityParticipant participant = convertToEntity(dto);
        System.out.println("转换后的实体: " + participant);

        try {
            int result = activityParticipantMapper.insert(participant);
            System.out.println("数据库插入结果: " + result);
            return result > 0;
        } catch (DuplicateKeyException ex) {
            System.out.println("捕获到DuplicateKeyException: " + ex.getMessage());
            // 并发情况下可能触发唯一键冲突，视为已报名
            return true;
        } catch (Exception ex) {
            System.out.println("数据库插入异常: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean cancelEnrollment(Integer activityId, String userId) {
        return activityParticipantMapper.deleteByActivityAndUser(activityId, userId) > 0;
    }

    @Override
    public boolean confirmParticipant(Integer activityId, String userId) {
        ActivityParticipant participant = activityParticipantMapper.selectByActivityAndUser(activityId, userId);
        if (participant != null) {
            participant.setStatus((byte)1); // 1表示已确认
            participant.setEnrollTime(new Date());
            return activityParticipantMapper.updateById(participant) > 0;
        }
        return false;
    }

    private ActivityParticipant convertToEntity(ActivityParticipantDTO dto) {
        ActivityParticipant participant = new ActivityParticipant();
        participant.setActivityId(dto.getActivityId());
        participant.setUserId(dto.getUserId());
        participant.setStatus(dto.getStatus() == null ? null : dto.getStatus().byteValue());
        participant.setEnrollTime(new Date());
        return participant;
    }
}