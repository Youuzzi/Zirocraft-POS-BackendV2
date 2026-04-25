package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.RecipeEntity;
import com.zirocraft.billingsoftware.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeRepository recipeRepository;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER')")
    public RecipeEntity saveRecipe(@RequestBody RecipeEntity recipe) {
        // Logika SaaS (storeId) akan otomatis terisi via BaseTenantEntity @PrePersist
        return recipeRepository.save(recipe);
    }

    @GetMapping("/item/{itemId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER')")
    public List<RecipeEntity> getByItem(@PathVariable Long itemId) {
        // Implementasi findByItemId pada repository diperlukan
        return recipeRepository.findAll().stream()
                .filter(r -> r.getItem().getId().equals(itemId))
                .toList();
    }
}