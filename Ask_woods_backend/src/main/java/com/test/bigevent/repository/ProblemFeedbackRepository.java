package com.test.bigevent.repository;

import com.test.bigevent.pojo.entity.ProblemFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProblemFeedbackRepository extends JpaRepository<ProblemFeedback, Long> {
    List<ProblemFeedback> findByUserIdOrderByCreatedAtDesc(String userId);
} 