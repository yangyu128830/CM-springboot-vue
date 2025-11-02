package com.test.bigevent.repository;

import com.test.bigevent.pojo.entity.CommunityActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ActivityRepository extends JpaRepository<CommunityActivity, Integer> {
        @Query("SELECT a FROM CommunityActivity a WHERE a.category = :category ORDER BY a.startTime DESC")
        List<CommunityActivity> findByCategory(Integer category);

        @Query("SELECT a FROM CommunityActivity a WHERE a.isHot = 1 ORDER BY a.startTime DESC")
        List<CommunityActivity> findHotActivities();
    }

