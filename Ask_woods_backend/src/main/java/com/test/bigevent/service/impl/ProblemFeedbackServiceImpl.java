package com.test.bigevent.service.impl;

import com.test.bigevent.pojo.dto.ProblemFeedbackDTO;
import com.test.bigevent.pojo.entity.ProblemFeedback;
import com.test.bigevent.repository.ProblemFeedbackRepository;
import com.test.bigevent.service.ProblemFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProblemFeedbackServiceImpl implements ProblemFeedbackService {

    @Autowired
    private ProblemFeedbackRepository problemFeedbackRepository;

    private static final String UPLOAD_DIR = "uploads/problems/";

    @Override
    public ProblemFeedback submitFeedback(String userId, ProblemFeedbackDTO dto, List<MultipartFile> images) {
        // 创建上传目录
        createUploadDirectory();

        // 保存图片文件
        List<String> imageUrls = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            for (MultipartFile image : images) {
                if (!image.isEmpty()) {
                    String imageUrl = saveImage(image);
                    if (imageUrl != null) {
                        imageUrls.add(imageUrl);
                    }
                }
            }
        }

        // 创建问题反馈记录
        ProblemFeedback feedback = new ProblemFeedback();
        feedback.setUserId(userId);
        feedback.setProblemType(dto.getType());
        feedback.setDescription(dto.getDescription());
        feedback.setContactPerson(dto.getContactPerson());
        feedback.setContactInfo(dto.getContact());
        feedback.setImageUrls(String.join(",", imageUrls));
        feedback.setStatus(1); // 待处理
        feedback.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        feedback.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        return problemFeedbackRepository.save(feedback);
    }

    @Override
    public List<ProblemFeedback> getUserFeedbacks(String userId) {
        return problemFeedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public boolean cancelFeedback(Long feedbackId, String userId) {
        try {
            ProblemFeedback feedback = problemFeedbackRepository.findById(feedbackId).orElse(null);
            if (feedback != null && feedback.getUserId().equals(userId)) {
                // 只能取消待处理状态的反馈
                if (feedback.getStatus() == 1) {
                    feedback.setStatus(4); // 4表示已取消
                    feedback.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                    problemFeedbackRepository.save(feedback);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void createUploadDirectory() {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String saveImage(MultipartFile image) {
        try {
            // 生成唯一文件名
            String originalFilename = image.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = Paths.get(UPLOAD_DIR + filename);
            Files.copy(image.getInputStream(), filePath);

            // 返回文件URL
            return "/uploads/problems/" + filename;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
} 