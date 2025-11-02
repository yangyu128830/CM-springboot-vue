package com.test.bigevent.repository;

import com.test.bigevent.pojo.dto.ActivityParticipantDTO;
import com.test.bigevent.pojo.entity.ActivityParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;

public interface ActivityParticipantRepository extends JpaRepository<ActivityParticipant, Integer> {
    default boolean enrollActivity(ActivityParticipantDTO dto) {
        ActivityParticipant participant = new ActivityParticipant();
        participant.setActivityId(dto.getActivityId());
        participant.setUserId(dto.getUserId());
        participant.setStatus(dto.getStatus() == null ? null : dto.getStatus().byteValue());
        participant.setEnrollTime(new Date());
        save(participant);
        return true;
    }

    @Modifying
    @Query("UPDATE ActivityParticipant ap SET ap.status = 2 WHERE ap.activityId = :activityId AND ap.userId = :userId")
    boolean cancelEnrollment(@Param("activityId") Integer activityId, @Param("userId") String userId);

    @Modifying
    @Query("UPDATE ActivityParticipant ap SET ap.status = 1 WHERE ap.activityId = :activityId AND ap.userId = :userId")
    boolean confirmParticipant(@Param("activityId") Integer activityId, @Param("userId") String userId);

    boolean deleteByActivityIdAndUserId(Integer activityId, String userId);
}