package com.test.bigevent.service;

import com.test.bigevent.pojo.dto.ActivityDTO;
import com.test.bigevent.pojo.dto.ActivityQueryDTO;
import com.test.bigevent.pojo.entity.CommunityActivity;

import java.util.List;

public interface ActivityService {
        void createActivity(ActivityDTO activityDTO);
        void updateActivity(Integer id, ActivityDTO activityDTO);
        void deleteActivity(Integer id);
        CommunityActivity getActivityById(Integer id);
        List<CommunityActivity> listActivities(ActivityQueryDTO queryDTO);
        void enrollActivity(Integer activityId, String userId);
    }
