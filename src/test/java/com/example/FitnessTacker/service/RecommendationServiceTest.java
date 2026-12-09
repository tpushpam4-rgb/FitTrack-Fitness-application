package com.example.FitnessTacker.service;

import com.example.FitnessTacker.Model.Activity;
import com.example.FitnessTacker.Model.Recommendations;
import com.example.FitnessTacker.Model.User;
import com.example.FitnessTacker.dto.RecommendationRequest;
import com.example.FitnessTacker.repository.ActivityRepository;
import com.example.FitnessTacker.repository.RecommendationRepository;
import com.example.FitnessTacker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {
    @Mock RecommendationRepository recommendationRepository;
    @Mock UserRepository userRepository;
    @Mock ActivityRepository activityRepository;
    @InjectMocks RecommendationService service;

    private User recipient;
    private User sender;
    private Activity recipientActivity;

    @BeforeEach
    void setUp() {
        recipient = User.builder().id("recipient-1").build();
        sender = User.builder().id("sender-1").build();
        recipientActivity = Activity.builder().id("activity-1").user(recipient).build();
    }

    @Test
    void userCannotReadAnotherUsersRecommendations() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.getAllRecommendations("recipient-1", "sender-1"));
        assertEquals(403, error.getStatusCode().value());
        verifyNoInteractions(recommendationRepository);
    }

    @Test
    void userCannotReadRecommendationsForAnotherUsersActivity() {
        when(activityRepository.findById("activity-1")).thenReturn(Optional.of(recipientActivity));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.getActivityRecommendation("activity-1", "sender-1"));

        assertEquals(403, error.getStatusCode().value());
        verifyNoInteractions(recommendationRepository);
    }

    @Test
    void cannotAttachRecommendationToActivityNotOwnedByNamedRecipient() {
        User anotherUser = User.builder().id("someone-else").build();
        Activity otherActivity = Activity.builder().id("activity-2").user(anotherUser).build();
        RecommendationRequest request = new RecommendationRequest();
        request.setUserId("recipient-1");
        request.setActivityId("activity-2");

        when(userRepository.findById("recipient-1")).thenReturn(Optional.of(recipient));
        when(activityRepository.findById("activity-2")).thenReturn(Optional.of(otherActivity));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.generateRecommendation(request, "sender-1"));

        assertEquals(403, error.getStatusCode().value());
        verify(recommendationRepository, never()).save(any());
    }

    @Test
    void authenticatedUserCanReadOwnRecommendations() {
        when(recommendationRepository.findByUserId("recipient-1")).thenReturn(java.util.List.of());
        assertTrue(service.getAllRecommendations("recipient-1", "recipient-1").isEmpty());
        verify(recommendationRepository).findByUserId("recipient-1");
    }
}
