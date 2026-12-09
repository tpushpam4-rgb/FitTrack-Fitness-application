package com.example.FitnessTacker.controller;

import com.example.FitnessTacker.dto.ActivityRequest;
import com.example.FitnessTacker.dto.ActivityResponse;
import com.example.FitnessTacker.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityService activityService;

    @PostMapping
    public ResponseEntity<ActivityResponse> trackActivity(
            @RequestBody ActivityRequest request, Authentication authentication) {
        return ResponseEntity.ok(activityService.trackActivity(request, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponse>> getUserActivities(Authentication authentication) {
        return ResponseEntity.ok(activityService.getUserActivities(authentication.getName()));
    }

    @GetMapping("/jdbc-count")
    public ResponseEntity<Map<String, Long>> getActivityCountUsingJdbc(Authentication authentication) {
        long count = activityService.countActivitiesUsingJdbc(authentication.getName());
        return ResponseEntity.ok(Map.of("activityCount", count));
    }
}
