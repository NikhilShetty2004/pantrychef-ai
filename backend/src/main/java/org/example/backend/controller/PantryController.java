package org.example.backend.controller;

import org.example.backend.dto.PantryItemDto;
import org.example.backend.service.PantryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pantry")
public class PantryController {

    private final PantryService pantryService;

    public PantryController(PantryService pantryService) {
        this.pantryService = pantryService;
    }

    @GetMapping
    public List<PantryItemDto> findAll() {
        return pantryService.findAll();
    }

    @PostMapping
    public PantryItemDto create(@Valid @RequestBody PantryItemDto dto) {
        return pantryService.create(dto);
    }

    @PutMapping("/{id}")
    public PantryItemDto update(@PathVariable Long id, @Valid @RequestBody PantryItemDto dto) {
        return pantryService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        pantryService.delete(id);
    }
}
