package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.IngredientEntity;
import com.zirocraft.billingsoftware.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientRepository ingredientRepository;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER')")
    public IngredientEntity addIngredient(@RequestBody IngredientEntity ingredient) {
        return ingredientRepository.save(ingredient);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER', 'ROLE_USER')")
    public List<IngredientEntity> getAll() {
        return ingredientRepository.findAll();
    }
}