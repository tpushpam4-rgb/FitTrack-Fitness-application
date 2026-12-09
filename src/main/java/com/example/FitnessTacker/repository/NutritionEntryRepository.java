package com.example.FitnessTacker.repository;

import com.example.FitnessTacker.Model.NutritionEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NutritionEntryRepository extends JpaRepository<NutritionEntry, String> {
    List<NutritionEntry> findByUserIdOrderByLoggedAtDesc(String userId);
}
