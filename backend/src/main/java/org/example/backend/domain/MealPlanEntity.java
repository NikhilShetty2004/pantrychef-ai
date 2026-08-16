package org.example.backend.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "meal_plan")
public class MealPlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DietType dietType;

    @Lob
    @Column(nullable = false)
    private String planJson;

    @Column(nullable = false)
    private Instant createdAt;

    protected MealPlanEntity() {
        // JPA
    }

    public MealPlanEntity(DietType dietType, String planJson, Instant createdAt) {
        this.dietType = dietType;
        this.planJson = planJson;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public DietType getDietType() {
        return dietType;
    }

    public String getPlanJson() {
        return planJson;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
