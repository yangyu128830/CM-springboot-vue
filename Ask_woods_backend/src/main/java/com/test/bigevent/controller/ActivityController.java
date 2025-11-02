package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.ActivityDTO;
import com.test.bigevent.pojo.dto.ActivityQueryDTO;
import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.service.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
@Validated
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @PostMapping
    @Operation(summary = "创建活动")
    public Result createActivity(@RequestBody @Valid ActivityDTO activityDTO) {
        activityService.createActivity(activityDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新活动")
    public Result updateActivity(@PathVariable Integer id, @RequestBody @Valid ActivityDTO activityDTO) {
        System.out.println("=== ActivityController.updateActivity() 被调用 ===");
        System.out.println("路径参数 ID: " + id);
        System.out.println("请求体数据: " + activityDTO);
        
        try {
            activityService.updateActivity(id, activityDTO);
            System.out.println("活动更新成功");
            return Result.success("活动更新成功");
        } catch (Exception e) {
            System.out.println("活动更新失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("活动更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除活动")
    public Result deleteActivity(@PathVariable Integer id) {
        activityService.deleteActivity(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取活动详情")
    public Result getActivity(@PathVariable Integer id) {
        return Result.success(activityService.getActivityById(id));
    }

    @GetMapping
    @Operation(summary = "分页查询活动")
    public Result listActivities(ActivityQueryDTO queryDTO) {
        return Result.success(activityService.listActivities(queryDTO));
    }

    @PostMapping("/{id}/enroll")
    @Operation(summary = "报名参加活动")
    public Result enrollActivity(@PathVariable Integer id, @RequestParam String userId) {
        activityService.enrollActivity(id, userId);
        return Result.success();
    }
}
