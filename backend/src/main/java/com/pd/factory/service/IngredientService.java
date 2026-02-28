package com.pd.factory.service;

import com.pd.factory.dto.IngredientDto;
import com.pd.factory.exception.ConflictException;
import com.pd.factory.exception.ResourceNotFoundException;
import com.pd.factory.model.Ingredient;
import com.pd.factory.repository.IngredientRepository;
import com.pd.factory.repository.ProductCompositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final ProductCompositionRepository productCompositionRepository;

    public IngredientService(IngredientRepository ingredientRepository,
                             ProductCompositionRepository productCompositionRepository) {
        this.ingredientRepository = ingredientRepository;
        this.productCompositionRepository = productCompositionRepository;
    }

    @Transactional(readOnly = true)
    public List<IngredientDto> findAll() {
        return ingredientRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public IngredientDto findById(Long id) {
        Ingredient entity = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", "id", id));
        return toDto(entity);
    }

    @Transactional
    public IngredientDto create(IngredientDto dto) {
        Ingredient entity = new Ingredient(dto.getName(), dto.getStockQuantity());
        entity = ingredientRepository.save(entity);
        return toDto(entity);
    }

    @Transactional
    public IngredientDto update(Long id, IngredientDto dto) {
        Ingredient entity = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", "id", id));
        entity.setName(dto.getName());
        entity.setStockQuantity(dto.getStockQuantity());
        entity = ingredientRepository.save(entity);
        return toDto(entity);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!ingredientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ingredient", "id", id);
        }
        if (productCompositionRepository.existsByIngredientId(id)) {
            throw new ConflictException("Cannot delete ingredient: it is used in one or more product compositions. Remove it from products first.");
        }
        ingredientRepository.deleteById(id);
    }

    private IngredientDto toDto(Ingredient entity) {
        return new IngredientDto(entity.getId(), entity.getName(), entity.getStockQuantity());
    }
}
