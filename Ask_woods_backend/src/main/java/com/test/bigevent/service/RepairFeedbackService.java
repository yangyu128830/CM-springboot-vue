package com.test.bigevent.service;

import com.test.bigevent.pojo.dto.RepairFeedbackDTO;
import com.test.bigevent.pojo.entity.RepairFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * 设备报修服务接口
 */
public interface RepairFeedbackService {

    /**
     * 提交设备报修申请
     */
    RepairFeedback submitRepairFeedback(String userId, RepairFeedbackDTO dto, List<MultipartFile> images);

    /**
     * 获取用户的报修记录列表
     */
    List<RepairFeedback> getUserRepairFeedbacks(String userId);

    /**
     * 根据ID获取报修记录详情
     */
    RepairFeedback getRepairFeedbackById(Long feedbackId);

    /**
     * 更新报修记录状态
     */
    RepairFeedback updateRepairStatus(Long feedbackId, Integer status);

    /**
     * 获取所有报修记录（管理员用）
     */
    Page<RepairFeedback> getAllRepairFeedbacks(Integer status, String deviceType, String urgencyLevel, Pageable pageable);

    /**
     * 取消设备报修申请
     */
    boolean cancelRepairFeedback(Long feedbackId, String userId);
}
