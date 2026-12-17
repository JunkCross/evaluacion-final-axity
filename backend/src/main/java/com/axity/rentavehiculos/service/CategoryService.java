package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.CategoryResponse;
import com.axity.rentavehiculos.mapper.EntityMapper;
import com.axity.rentavehiculos.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(EntityMapper::toResponse).toList();
    }
}
