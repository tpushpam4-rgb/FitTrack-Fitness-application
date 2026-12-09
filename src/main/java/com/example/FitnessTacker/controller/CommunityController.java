package com.example.FitnessTacker.controller;

import com.example.FitnessTacker.dto.CommunityUserResponse;
import com.example.FitnessTacker.repository.UserRepository;
import com.example.FitnessTacker.service.ActivityService;
import com.example.FitnessTacker.dto.ActivityResponse;
import org.springframework.web.bind.annotation.PathVariable;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommunityController {
    private final UserRepository userRepository;
    private final ActivityService activityService;

    @GetMapping("/users/community")
    public List<CommunityUserResponse> getCommunityUsers(Authentication authentication) {
        return userRepository.findAll().stream()
                .filter(user -> !user.getId().equals(authentication.getName()))
                .map(user -> new CommunityUserResponse(user.getId(), user.getFirstName(), user.getLastName()))
                .toList();
    }

    @GetMapping("/community/users/{userId}/activities")
    public List<ActivityResponse> getCommunityActivities(@PathVariable String userId) {
        return activityService.getUserActivities(userId);
    }
}
