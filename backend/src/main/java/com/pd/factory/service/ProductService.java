package com.pd.factory.service;

import com.pd.factory.dto.ProductCompositionDto;
import com.pd.factory.dto.ProductDto;
import com.pd.factory.exception.ResourceNotFoundException;
import com.pd.factory.model.Ingredient;
import com.pd.factory.model.Product;
import com.pd.factory.model.ProductComposition;
import com.pd.factory.repository.IngredientRepository;
import com.pd.factory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final IngredientRepository ingredientRepository;

    public ProductService(ProductRepository productRepository, IngredientRepository ingredientRepository) {
        this.productRepository = productRepository;
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> findAll() {
        return productRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDto> findAllWithCompositions() {
        return productRepository.findAllWithCompositions().stream()
                .map(this::toDtoWithCompositions)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductDto findById(Long id) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return toDtoWithCompositions(entity);
    }

    @Transactional
    public ProductDto create(ProductDto dto) {
        Product entity = new Product(dto.getName(), dto.getPrice());
        entity = productRepository.save(entity);
        addCompositionsFromDto(entity, dto.getCompositions());
        entity = productRepository.save(entity);
        return toDtoWithCompositions(entity);
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        entity.setName(dto.getName());
        entity.setPrice(dto.getPrice());
        entity.getCompositions().clear();
        addCompositionsFromDto(entity, dto.getCompositions());
        entity = productRepository.save(entity);
        return toDtoWithCompositions(entity);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id);
        }
        productRepository.deleteById(id);
    }

    private void addCompositionsFromDto(Product product, List<ProductCompositionDto> compositionDtos) {
        if (compositionDtos == null) return;
        for (ProductCompositionDto compDto : compositionDtos) {
            Ingredient ingredient = ingredientRepository.findById(compDto.getIngredientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient", "id", compDto.getIngredientId()));
            ProductComposition comp = new ProductComposition(product, ingredient, compDto.getRequiredQuantity());
            product.getCompositions().add(comp);
        }
    }

    private ProductDto toDto(Product entity) {
        ProductDto dto = new ProductDto(entity.getId(), entity.getName(), entity.getPrice());
        dto.setCompositions(new ArrayList<>());
        return dto;
    }

    private ProductDto toDtoWithCompositions(Product entity) {
        ProductDto dto = new ProductDto(entity.getId(), entity.getName(), entity.getPrice());
        List<ProductCompositionDto> compDtos = entity.getCompositions().stream()
                .map(c -> new ProductCompositionDto(
                        c.getId(),
                        c.getIngredient().getId(),
                        c.getIngredient().getName(),
                        c.getRequiredQuantity()
                ))
                .collect(Collectors.toList());
        dto.setCompositions(compDtos);
        return dto;
    }
}
