package com.zirocraft.billingsoftware.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zirocraft.billingsoftware.io.ItemRequest;
import com.zirocraft.billingsoftware.io.ItemResponse;
import com.zirocraft.billingsoftware.io.PaginatedResponse;
import com.zirocraft.billingsoftware.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@Tag(name = "Items", description = "Product catalog and inventory")
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "Get All Items", description = "Mendapatkan daftar produk dengan pagination")
    @GetMapping("/items")
    public ResponseEntity<PaginatedResponse<ItemResponse>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(itemService.fetchItems(page, size));
    }

    @Operation(summary = "Add New Item", description = "Menambah produk baru beserta upload gambar (Admin)")
    @PostMapping("/admin/items")
    public ResponseEntity<ItemResponse> addItem(
            @RequestPart("item") String itemString,
            @RequestPart("file") MultipartFile file) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        ItemRequest request = mapper.readValue(itemString, ItemRequest.class);
        return new ResponseEntity<>(itemService.add(request, file), HttpStatus.CREATED);
    }

    @Operation(summary = "Update Item", description = "Mengubah data atau gambar produk (Admin)")
    @PutMapping("/admin/items/{itemId}")
    public ResponseEntity<ItemResponse> updateItem(
            @PathVariable String itemId,
            @RequestPart("item") String itemString,
            @RequestPart(value = "file", required = false) MultipartFile file) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        ItemRequest request = mapper.readValue(itemString, ItemRequest.class);

        return ResponseEntity.ok(itemService.update(itemId, request, file));
    }

    @Operation(summary = "Delete Item", description = "Soft-delete produk dari katalog (Admin)")
    @DeleteMapping("/admin/items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable String itemId) {
        itemService.deleteItem(itemId);
        return ResponseEntity.noContent().build();
    }
}