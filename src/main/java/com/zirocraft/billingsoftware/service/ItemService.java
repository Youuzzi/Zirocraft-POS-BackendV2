package com.zirocraft.billingsoftware.service;

import com.zirocraft.billingsoftware.io.ItemRequest;
import com.zirocraft.billingsoftware.io.ItemResponse;
import com.zirocraft.billingsoftware.io.PaginatedResponse; // Tambah import ini
import org.springframework.web.multipart.MultipartFile;

public interface ItemService {
    ItemResponse add(ItemRequest request, MultipartFile file);
    ItemResponse update(String itemId, ItemRequest request, MultipartFile file);

    // UBAH BARIS INI: Dari List menjadi PaginatedResponse
    PaginatedResponse<ItemResponse> fetchItems(int page, int size);

    void deleteItem(String itemId);
}