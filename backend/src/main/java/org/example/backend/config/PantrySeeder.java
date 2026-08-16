package org.example.backend.config;

import org.example.backend.domain.PantryItem;
import org.example.backend.domain.PantryUnit;
import org.example.backend.repository.PantryItemRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Order(1)
public class PantrySeeder implements ApplicationRunner {

    private final PantryItemRepository repository;

    public PantrySeeder(PantryItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) return;

        repository.saveAll(java.util.List.of(
                new PantryItem("Chickpeas (canned)", 2, PantryUnit.PIECE, "Canned", null),
                new PantryItem("Basmati rice", 1, PantryUnit.KG, "Grains", null),
                new PantryItem("Eggs", 6, PantryUnit.PIECE, "Dairy", LocalDate.now().plusDays(10)),
                new PantryItem("Spinach", 200, PantryUnit.G, "Produce", LocalDate.now().plusDays(2)),
                new PantryItem("Garlic", 5, PantryUnit.PIECE, "Produce", LocalDate.now().plusDays(20)),
                new PantryItem("Olive oil", 500, PantryUnit.ML, "Other", null),
                new PantryItem("Parmesan", 100, PantryUnit.G, "Dairy", LocalDate.now().plusDays(15)),
                new PantryItem("Pasta", 500, PantryUnit.G, "Grains", null)
        ));
    }
}
