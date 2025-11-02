package com.test.bigevent.mapper;


import com.test.bigevent.pojo.entity.ActivityParticipant;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface ActivityParticipantMapper{
    @Insert("INSERT INTO activity_participants (activity_id, user_id, enroll_time, status) VALUES (#{activityId}, #{userId}, #{enrollTime}, COALESCE(#{status}, 0))")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityParticipant participant);

    @Delete("DELETE FROM activity_participants WHERE activity_id = #{activityId} AND user_id = #{userId}")
    int deleteByActivityAndUser(@Param("activityId") Integer activityId, @Param("userId") String userId);

    @Select("SELECT id, activity_id AS activityId, user_id AS userId, enroll_time AS enrollTime, status FROM activity_participants WHERE activity_id = #{activityId} AND user_id = #{userId} LIMIT 1")
    ActivityParticipant selectByActivityAndUser(@Param("activityId") Integer activityId, @Param("userId") String userId);

    @Update("UPDATE activity_participants SET status = #{status}, enroll_time = #{enrollTime} WHERE id = #{id}")
    int updateById(ActivityParticipant participant);

    @Select("SELECT COUNT(*) > 0 FROM activity_participants WHERE activity_id = #{activityId} AND user_id = #{userId}")
    boolean isUserEnrolled(@Param("activityId") Integer activityId, @Param("userId") String userId);

    @Insert("INSERT INTO activity_participants (activity_id, user_id, enroll_time, status) VALUES (#{activityId}, #{userId}, NOW(), 0)")
    int enrollActivity(@Param("activityId") Integer activityId, @Param("userId") String userId);
}