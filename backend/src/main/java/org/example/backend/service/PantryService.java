package org.example.backend.service;

import org.example.backend.domain.PantryItem;
import org.example.backend.dto.PantryItemDto;
import org.example.backend.repository.PantryItemRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PantryService {

    private final PantryItemRepository repository;

    public PantryService(PantryItemRepository repository) {
        this.repository = repository;
    }

    public List<PantryItemDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    public PantryItemDto create(PantryItemDto dto) {
        PantryItem saved = repository.save(
                new PantryItem(dto.name(), dto.quantity(), dto.unit(), dto.category(), dto.expiresOn()));
        return toDto(saved);
    }

    public PantryItemDto update(Long id, PantryItemDto dto) {
        PantryItem item = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pantry item " + id + " not found"));
        item.setName(dto.name());
        item.setQuantity(dto.quantity());
        item.setUnit(dto.unit());
        item.setCategory(dto.category());
        item.setExpiresOn(dto.expiresOn());
        return toDto(repository.save(item));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    private PantryItemDto toDto(PantryItem item) {
        return new PantryItemDto(item.getId(), item.getName(), item.getQuantity(), item.getUnit(),
                item.getCategory(), item.getExpiresOn());
    }
}
