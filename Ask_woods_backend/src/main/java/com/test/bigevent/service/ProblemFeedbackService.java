package com.test.bigevent.service;

import com.test.bigevent.pojo.dto.ProblemFeedbackDTO;
import com.test.bigevent.pojo.entity.ProblemFeedback;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ProblemFeedbackService {
    ProblemFeedback submitFeedback(String userId, ProblemFeedbackDTO dto, List<MultipartFile> images);
    List<ProblemFeedback> getUserFeedbacks(String userId);
    boolean cancelFeedback(Long feedbackId, String userId);
}