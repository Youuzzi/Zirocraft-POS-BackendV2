package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.io.RecipeLineResponse;
import com.zirocraft.billingsoftware.io.RecipeMapRequest;
import com.zirocraft.billingsoftware.service.impl.RecipeServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeServiceImpl recipeService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER')")
    public ResponseEntity<Void> saveRecipe(@RequestBody @Valid RecipeMapRequest request,
                                           Authentication auth) {
        recipeService.saveRecipeMap(request.getItemId(), request.getIngredients(), auth.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/item/{itemId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER')")
    public List<RecipeLineResponse> getByItem(@PathVariable String itemId) {
        return recipeService.getRecipeByItem(itemId);
    }
}