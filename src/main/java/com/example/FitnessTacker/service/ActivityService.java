package com.example.FitnessTacker.service;

import com.example.FitnessTacker.Model.Activity;
import com.example.FitnessTacker.Model.User;
import com.example.FitnessTacker.dao.ActivityJdbcDao;
import com.example.FitnessTacker.dto.ActivityRequest;
import com.example.FitnessTacker.dto.ActivityResponse;
import com.example.FitnessTacker.repository.ActivityRepository;
import com.example.FitnessTacker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final ActivityJdbcDao activityJdbcDao;

    public ActivityResponse trackActivity(ActivityRequest request, String authenticatedUserId) {
        User user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new RuntimeException("Authenticated user was not found"));
        Activity activity = Activity.builder()
                .user(user)
                .type(request.getType())
                .additionalMetrics(request.getAdditionalMetrics())
                .caloriesBurned(request.getCaloriesBurned())
                .duration(request.getDuration())
                .startTime(request.getStartTime())
                .build();
        return mapToResponse(activityRepository.save(activity));
    }

    public List<ActivityResponse> getUserActivities(String userId) {
        return activityRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public long countActivitiesUsingJdbc(String userId) {
        return activityJdbcDao.countActivitiesForUser(userId);
    }

    private ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setUserId(activity.getUser().getId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurned(activity.getCaloriesBurned());
        response.setAdditionalMetrics(activity.getAdditionalMetrics());
        response.setStartTime(activity.getStartTime());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdatedAt(activity.getUpdatedAt());
        return response;
    }
}
