package com.test.bigevent.service.impl;

import com.test.bigevent.pojo.dto.RepairFeedbackDTO;
import com.test.bigevent.pojo.entity.RepairFeedback;
import com.test.bigevent.repository.RepairFeedbackRepository;
import com.test.bigevent.service.RepairFeedbackService;
import com.test.bigevent.utils.ImageUploadUtil;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备报修服务实现类
 */
@Service
public class RepairFeedbackServiceImpl implements RepairFeedbackService {

    @Autowired
    private RepairFeedbackRepository repairFeedbackRepository;

    // 图片上传目录
    private static final String UPLOAD_DIR = "uploads/repairs/";

    @Override
    public RepairFeedback submitRepairFeedback(String userId, RepairFeedbackDTO dto, List<MultipartFile> images) {
        // 保存图片文件
        List<String> imageUrls = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            for (MultipartFile image : images) {
                if (!image.isEmpty()) {
                    try {
                        String imageUrl = ImageUploadUtil.saveImage(image, UPLOAD_DIR);
                        imageUrls.add(imageUrl);
                    } catch (IOException e) {
                        throw new RuntimeException("保存图片失败：" + e.getMessage(), e);
                    }
                }
            }
        }

// 创建报修记录
        RepairFeedback feedback = new RepairFeedback();
        feedback.setUserId(userId);
        feedback.setDeviceType(dto.getType());
        feedback.setLocation(dto.getLocation());
        feedback.setDescription(dto.getDescription());
        feedback.setContactPerson(dto.getContactPerson());
        feedback.setContactInfo(dto.getContact());
        feedback.setUrgencyLevel(dto.getUrgency());
        feedback.setImageUrls(String.join(",", imageUrls));
        feedback.setStatus(1); // 待处理
        feedback.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        feedback.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        return repairFeedbackRepository.save(feedback);

    }

    @Override
    public List<RepairFeedback> getUserRepairFeedbacks(String userId) {
        return repairFeedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public RepairFeedback getRepairFeedbackById(Long feedbackId) {
        return repairFeedbackRepository.findById(feedbackId).orElse(null);
    }

    @Override
    public RepairFeedback updateRepairStatus(Long feedbackId, Integer status) {
        RepairFeedback feedback = repairFeedbackRepository.findById(feedbackId).orElse(null);
        if (feedback != null) {
            feedback.setStatus(status);
            feedback.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            return repairFeedbackRepository.save(feedback);
        }
        return null;
    }

    @Override
    public Page<RepairFeedback> getAllRepairFeedbacks(Integer status, String deviceType, String urgencyLevel, Pageable pageable) {
        Specification<RepairFeedback> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null && status != 0) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(deviceType)) {
                predicates.add(cb.like(root.get("deviceType"), "%" + deviceType + "%"));
            }

            if (StringUtils.hasText(urgencyLevel)) {
                predicates.add(cb.equal(root.get("urgencyLevel"), urgencyLevel));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return repairFeedbackRepository.findAll(spec, pageable);
    }

    @Override
    public boolean cancelRepairFeedback(Long feedbackId, String userId) {
        try {
            RepairFeedback feedback = repairFeedbackRepository.findById(feedbackId).orElse(null);
            if (feedback != null && feedback.getUserId().equals(userId)) {
                // 只能取消待处理状态的报修申请
                if (feedback.getStatus() == 1) {
                    feedback.setStatus(4); // 4表示已取消
                    feedback.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                    repairFeedbackRepository.save(feedback);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
