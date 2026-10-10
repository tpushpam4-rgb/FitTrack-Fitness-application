package com.example.FitnessTacker.wellness;

import com.example.FitnessTacker.Model.NutritionEntry;
import com.example.FitnessTacker.Model.User;
import com.example.FitnessTacker.Model.WeightEntry;
import com.example.FitnessTacker.repository.NutritionEntryRepository;
import com.example.FitnessTacker.repository.UserRepository;
import com.example.FitnessTacker.repository.WeightEntryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WellnessController {
    private final UserRepository userRepository;
    private final WeightEntryRepository weightRepository;
    private final NutritionEntryRepository nutritionRepository;

    @GetMapping("/weight")
    public List<WeightEntry> getWeightEntries(Authentication authentication) {
        return weightRepository.findByUserIdOrderByLoggedAtDesc(currentUserId(authentication));
    }

    @PostMapping("/weight")
    @ResponseStatus(HttpStatus.CREATED)
    public WeightEntry addWeight(@Valid @RequestBody WeightRequest request, Authentication authentication) {
        User user = findCurrentUser(authentication);
        WeightEntry entry = new WeightEntry();
        entry.setUser(user);
        entry.setWeightKg(request.weightKg());
        entry.setNotes(request.notes());
        return weightRepository.save(entry);
    }

    @GetMapping("/nutrition")
    public List<NutritionEntry> getNutritionEntries(Authentication authentication) {
        return nutritionRepository.findByUserIdOrderByLoggedAtDesc(currentUserId(authentication));
    }

    @PostMapping("/nutrition")
    @ResponseStatus(HttpStatus.CREATED)
    public NutritionEntry addNutrition(@Valid @RequestBody NutritionRequest request, Authentication authentication) {
        NutritionEntry entry = new NutritionEntry();
        entry.setUser(findCurrentUser(authentication));
        entry.setFoodName(request.foodName());
        entry.setCalories(request.calories());
        entry.setProteinGrams(request.proteinGrams());
        entry.setCarbsGrams(request.carbsGrams());
        entry.setFatGrams(request.fatGrams());
        return nutritionRepository.save(entry);
    }

    private String currentUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        return authentication.getName();
    }

    private User findCurrentUser(Authentication authentication) {
        return userRepository.findById(currentUserId(authentication))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account not found"));
    }
}
