package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.application.service.ActivityService;
import com.ebt.ebt_backendd.domain.model.Activity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    
    private final ActivityService activityService;
    
    @GetMapping("/recent")
    public ResponseEntity<List<Activity>> getRecentActivities(@RequestParam(defaultValue = "10") int limit) {
        log.info("Fetching recent activities with limit: {}", limit);
        List<Activity> activities = activityService.getRecentActivities(limit);
        return ResponseEntity.ok(activities);
    }
    
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Activity>> getCompanyActivities(
            @PathVariable Long companyId,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("Fetching activities for company ID: {} with limit: {}", companyId, limit);
        List<Activity> activities = activityService.getCompanyActivities(companyId, limit);
        return ResponseEntity.ok(activities);
    }
    
    @GetMapping("/type/{activityType}")
    public ResponseEntity<List<Activity>> getActivitiesByType(
            @PathVariable String activityType,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("Fetching activities by type: {} with limit: {}", activityType, limit);
        try {
            Activity.ActivityType type = Activity.ActivityType.valueOf(activityType.toUpperCase());
            List<Activity> activities = activityService.getActivitiesByType(type, limit);
            return ResponseEntity.ok(activities);
        } catch (IllegalArgumentException e) {
            log.error("Invalid activity type: {}", activityType);
            return ResponseEntity.badRequest().build();
        }
    }
}










