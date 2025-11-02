package com.test.bigevent.service.impl;

import com.test.bigevent.mapper.ActivityMapper;
import com.test.bigevent.mapper.ActivityParticipantMapper;
import com.test.bigevent.pojo.dto.ActivityDTO;
import com.test.bigevent.pojo.dto.ActivityQueryDTO;
import com.test.bigevent.pojo.entity.CommunityActivity;
import com.test.bigevent.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {
    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;
    @Override
    /**
     * 创建活动
     * @param activityDTO 活动信息
     */
    @Transactional
    public void createActivity(ActivityDTO activityDTO) {
        activityMapper.createActivity(activityDTO);
    }

    @Override
    /**
     * 更新活动
     * @param id          活动ID
     * @param activityDTO 更新后的活动信息
     */
    @Transactional
    public void updateActivity(Integer id, ActivityDTO activityDTO) {
        System.out.println("=== ActivityServiceImpl.updateActivity() 被调用 ===");
        System.out.println("活动ID: " + id);
        System.out.println("更新数据: " + activityDTO);
        
        try {
            // 先查询原始数据
            CommunityActivity originalActivity = activityMapper.getActivityById(id);
            System.out.println("原始活动数据: " + originalActivity);
            
            if (originalActivity == null) {
                System.out.println("错误：活动不存在，ID=" + id);
                throw new IllegalArgumentException("活动不存在");
            }
            
            // 执行更新
            System.out.println("开始执行更新操作...");
            activityMapper.updateActivity(id, activityDTO);
            System.out.println("更新操作执行完成");
            
            // 查询更新后的数据进行验证
            CommunityActivity updatedActivity = activityMapper.getActivityById(id);
            System.out.println("更新后活动数据: " + updatedActivity);
            
        } catch (Exception e) {
            System.out.println("更新活动时发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    /**
     * 删除活动
     * @param id 活动ID
     */
    @Transactional
    public void deleteActivity(Integer id) {
        activityMapper.deleteActivity(id);
    }

    @Override
    /**
     * 根据ID获取活动详情
     * @param id 活动ID
     * @return 活动实体
     */
    public CommunityActivity getActivityById(Integer id) {
        return activityMapper.getActivityById(id);
    }

    @Override
    public List<CommunityActivity> listActivities(ActivityQueryDTO queryDTO) {
        System.out.println("=== ActivityServiceImpl.listActivities() 被调用 ===");
        System.out.println("queryDTO: " + queryDTO);
        
        try {
            System.out.println("开始调用 activityMapper.listActivities...");
            List<CommunityActivity> result = activityMapper.listActivities(queryDTO);
            System.out.println("查询完成，结果数量: " + (result != null ? result.size() : "null"));
            System.out.println("查询结果: " + result);
            return result;
        } catch (Exception e) {
            System.out.println("查询活动列表时发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public void enrollActivity(Integer activityId, String userId) {
        CommunityActivity activity = activityMapper.getActivityById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        // 检查用户是否已报名
        boolean isEnrolled = activityParticipantMapper.isUserEnrolled(activityId, userId);
        if (isEnrolled) {
            throw new IllegalArgumentException("用户已报名该活动");
        }
        activityParticipantMapper.enrollActivity(activityId, userId);
    }


}