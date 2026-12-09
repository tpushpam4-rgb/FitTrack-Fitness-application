package com.example.FitnessTacker.service;

import com.example.FitnessTacker.Model.Activity;
import com.example.FitnessTacker.Model.Recommendations;
import com.example.FitnessTacker.Model.User;
import com.example.FitnessTacker.dto.RecommendationRequest;
import com.example.FitnessTacker.dto.RecommendationResponse;
import com.example.FitnessTacker.repository.ActivityRepository;
import com.example.FitnessTacker.repository.RecommendationRepository;
import com.example.FitnessTacker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RecommendationService {
    private final RecommendationRepository recommendationRepository;
    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;

    /**
     * A logged-in community member may send a tip for another user's activity,
     * but the target user must own the selected activity. The sender identity
     * comes from the authenticated JWT, never from the request body.
     */
    public RecommendationResponse generateRecommendation(
            RecommendationRequest request, String authenticatedSenderId) {

        User recipient = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found"));

        Activity activity = activityRepository.findById(request.getActivityId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));

        if (!activity.getUser().getId().equals(recipient.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The selected activity does not belong to the specified recipient");
        }

        // Ensure the sender account is still present; identity is taken from JWT.
        userRepository.findById(authenticatedSenderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found"));

        Recommendations recommendation = Recommendations.builder()
                .user(recipient)
                .activity(activity)
                .improvements(request.getImprovements())
                .safety(request.getSafety())
                .suggestions(request.getSuggestions())
                .build();

        return mapToResponse(recommendationRepository.save(recommendation));
    }

    public List<RecommendationResponse> getAllRecommendations(
            String requestedUserId, String authenticatedUserId) {
        requireSameUser(requestedUserId, authenticatedUserId);
        return recommendationRepository.findByUserId(authenticatedUserId)
                .stream().map(this::mapToResponse).toList();
    }

    public List<RecommendationResponse> getActivityRecommendation(
            String activityId, String authenticatedUserId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));
        if (!activity.getUser().getId().equals(authenticatedUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view recommendations for your own activities");
        }
        return recommendationRepository.findByActivityId(activityId)
                .stream().map(this::mapToResponse).toList();
    }

    private void requireSameUser(String requestedUserId, String authenticatedUserId) {
        if (authenticatedUserId == null || !authenticatedUserId.equals(requestedUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own recommendations");
        }
    }

    private RecommendationResponse mapToResponse(Recommendations rec) {
        RecommendationResponse response = new RecommendationResponse();
        response.setId(rec.getId());
        response.setActivityId(rec.getActivity().getId());
        response.setActivityType(rec.getActivity().getType() != null
                ? rec.getActivity().getType().name() : null);
        response.setType(rec.getType());
        response.setRecommendation(rec.getRecommendation());
        response.setImprovements(rec.getImprovements());
        response.setSuggestions(rec.getSuggestions());
        response.setSafety(rec.getSafety());
        response.setCreatedAt(rec.getCreatedAt());
        response.setUpdatedAt(rec.getUpdatedAt());
        return response;
    }
}
