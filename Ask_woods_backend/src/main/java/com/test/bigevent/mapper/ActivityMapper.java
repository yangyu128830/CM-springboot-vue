package com.test.bigevent.mapper;

import com.test.bigevent.pojo.dto.ActivityDTO;
import com.test.bigevent.pojo.dto.ActivityQueryDTO;
import com.test.bigevent.pojo.entity.CommunityActivity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityMapper {

    @Insert("INSERT INTO community_activities (title, description, organizer_id, start_time, end_time, activity_time, location, category, is_hot, max_participants, status, created_at) " +
            "VALUES (#{title}, #{description}, #{organizerId}, #{startTimeAsDate}, #{endTimeAsDate}, #{activityTime}, #{location}, #{category}, #{isHot}, #{maxParticipants}, #{status}, CURRENT_TIMESTAMP)")
    void createActivity(ActivityDTO activityDTO);

    @Update("UPDATE community_activities SET " +
            "title = #{activityDTO.title}, " +
            "description = #{activityDTO.description}, " +
            "location = #{activityDTO.location}, " +
            "start_time = #{activityDTO.startTimeAsDate}, " +
            "end_time = #{activityDTO.endTimeAsDate}, " +
            "max_participants = #{activityDTO.maxParticipants}, " +
            "status = #{activityDTO.status}, " +
            "updated_at = CURRENT_TIMESTAMP " +
            "WHERE activity_id = #{activityId}")
    void updateActivity(@Param("activityId") Integer activityId, @Param("activityDTO") ActivityDTO activityDTO);

    @Delete("DELETE FROM community_activities WHERE activity_id = #{id}")
    void deleteActivity(Integer id);

    @Select("SELECT " +
        "activity_id AS activityId, " +
        "title, " +
        "description, " +
        "organizer_id AS organizerId, " +
        "start_time AS startTime, " +
        "end_time AS endTime, " +
        "location, " +
        "category, " +
        "is_hot AS isHot, " +
        "enroll_count AS enrollCount, " +
        "cover_url AS coverUrl, " +
        "max_participants AS maxParticipants, " +
        "current_participants AS currentParticipants, " +
        "status, " +
        "created_at AS createdAt, " +
        "updated_at AS updatedAt " +
        "FROM community_activities WHERE activity_id = #{id}")
    CommunityActivity getActivityById(Integer id);

    @SelectProvider(type = ActivitySqlProvider.class, method = "buildListActivitiesQuery")
    List<CommunityActivity> listActivities(ActivityQueryDTO queryDTO);

    @Insert("INSERT INTO activity_enrollments (activity_id, user_id) VALUES (#{activityId}, #{userId})")
    void enrollActivity(@Param("activityId") Integer activityId, @Param("userId") String userId);

    class ActivitySqlProvider {
        public String buildListActivitiesQuery(ActivityQueryDTO queryDTO) {
            System.out.println("=== ActivitySqlProvider.buildListActivitiesQuery() 被调用 ===");
            System.out.println("queryDTO: " + queryDTO);
            
            StringBuilder sql = new StringBuilder("SELECT ");
            sql.append("activity_id AS activityId, ");
            sql.append("title, ");
            sql.append("description, ");
            sql.append("organizer_id AS organizerId, ");
            sql.append("start_time AS startTime, ");
            sql.append("end_time AS endTime, ");
            sql.append("location, ");
            sql.append("category, ");
            sql.append("is_hot AS isHot, ");
            sql.append("enroll_count AS enrollCount, ");
            sql.append("cover_url AS coverUrl, ");
            sql.append("max_participants AS maxParticipants, ");
            sql.append("current_participants AS currentParticipants, ");
            sql.append("status, ");
            sql.append("created_at AS createdAt, ");
            sql.append("updated_at AS updatedAt ");
            sql.append("FROM community_activities WHERE 1=1");
            if (queryDTO.getCategory() != null) {
                sql.append(" AND category = #{category}");
            }
            if (queryDTO.getIsHot() != null) {
                sql.append(" AND is_hot = #{isHot}");
            }
            // 可以根据需要添加更多查询条件
            sql.append(" ORDER BY start_time DESC");
            
            String finalSql = sql.toString();
            System.out.println("生成的SQL: " + finalSql);
            return finalSql;
        }
    }  // class ActivitySqlProvider end 缩进调整，避免与下一行代码冲突。其他地方不做改动。
}
