package com.example.FitnessTacker.controller;

import com.example.FitnessTacker.dto.RecommendationRequest;
import com.example.FitnessTacker.dto.RecommendationResponse;
import com.example.FitnessTacker.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendation")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendationService;

    @PostMapping("/generate")
    public ResponseEntity<RecommendationResponse> generateRecommendation(
            @Valid @RequestBody RecommendationRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                recommendationService.generateRecommendation(request, authenticatedUserId(authentication)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendation(
            @PathVariable String userId, Authentication authentication) {
        return ResponseEntity.ok(recommendationService.getAllRecommendations(
                userId, authenticatedUserId(authentication)));
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<RecommendationResponse>> getActivityRecommendation(
            @PathVariable String activityId, Authentication authentication) {
        return ResponseEntity.ok(recommendationService.getActivityRecommendation(
                activityId, authenticatedUserId(authentication)));
    }

    private String authenticatedUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return authentication.getName();
    }
}
