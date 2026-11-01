package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.io.ItemResponse;
import com.zirocraft.billingsoftware.io.PaginatedResponse;
import com.zirocraft.billingsoftware.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller legacy untuk /admin/ingredients.
 * Deprecated: Gunakan /admin/items untuk kode produksi.
 */
@Deprecated
@RestController
@RequestMapping("/admin/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final ItemService itemService;

    @Deprecated
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER')")
    public ItemResponse addIngredient(
            @RequestParam String name,
            @RequestParam String categoryId) {
        throw new UnsupportedOperationException("Gunakan POST /admin/items dengan ItemRequest.");
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_OWNER', 'ROLE_SUPERVISOR')")
    public PaginatedResponse<ItemResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        return itemService.fetchItems(page, size);
    }
}