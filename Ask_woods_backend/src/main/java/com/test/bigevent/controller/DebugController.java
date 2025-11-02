package com.test.bigevent.controller;

import com.test.bigevent.mapper.ActivityParticipantMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    /**
     * 供前端自检用：检查用户是否报名了某活动
     * 返回兼容前端期望结构：{ code: 0, msg: "已报名" | "未报名" }
     */
    @GetMapping("/check-enrollment/{activityId}/{userId}")
    public Map<String, Object> checkEnrollment(@PathVariable Integer activityId, @PathVariable String userId) {
        boolean enrolled = activityParticipantMapper.isUserEnrolled(activityId, userId);
        Map<String, Object> resp = new HashMap<>();
        resp.put("code", 0);
        resp.put("msg", enrolled ? "已报名" : "未报名");
        return resp;
    }
}


