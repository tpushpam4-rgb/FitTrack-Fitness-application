package com.example.FitnessTacker.repository;

import com.example.FitnessTacker.Model.WeightEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WeightEntryRepository extends JpaRepository<WeightEntry, String> {
    List<WeightEntry> findByUserIdOrderByLoggedAtDesc(String userId);
}
