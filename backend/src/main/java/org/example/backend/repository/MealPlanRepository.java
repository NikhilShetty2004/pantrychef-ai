package org.example.backend.repository;

import org.example.backend.domain.MealPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MealPlanRepository extends JpaRepository<MealPlanEntity, Long> {
    List<MealPlanEntity> findAllByOrderByCreatedAtDesc();
}
