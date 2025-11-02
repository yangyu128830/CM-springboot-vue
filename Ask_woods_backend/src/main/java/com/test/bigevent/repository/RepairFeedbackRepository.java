package com.test.bigevent.repository;

import com.test.bigevent.pojo.entity.RepairFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RepairFeedbackRepository extends JpaRepository<RepairFeedback, Long>, JpaSpecificationExecutor<RepairFeedback> {

    /**
     * 根据用户ID查询报修记录，按创建时间倒序排列
     */
    List<RepairFeedback> findByUserIdOrderByCreatedAtDesc(String userId);

    /**
     * 根据状态查询报修记录
     */
    List<RepairFeedback> findByStatusOrderByCreatedAtDesc(Integer status);

    /**
     * 根据设备类型查询报修记录
     */
    List<RepairFeedback> findByDeviceTypeOrderByCreatedAtDesc(String deviceType);

    /**
     * 根据紧急程度查询报修记录
     */
    List<RepairFeedback> findByUrgencyLevelOrderByCreatedAtDesc(String urgencyLevel);
}
