package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.io.PaginatedResponse;
import com.zirocraft.billingsoftware.io.UserRequest;
import com.zirocraft.billingsoftware.io.UserResponse;
import com.zirocraft.billingsoftware.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/users")
@Tag(name = "Users", description = "User management - CRUD operations")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Register User", description = "Membuat akun user/kasir/admin baru")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerUser(@RequestBody UserRequest request) {
        try {
            return userService.createUser(request);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gagal buat user: " + e.getMessage());
        }
    }

    @Operation(summary = "Get All Users", description = "Mendapatkan daftar pengguna terdaftar dengan pagination")
    @GetMapping
    public PaginatedResponse<UserResponse> readUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return userService.readUsers(page, size);
    }

    @Operation(summary = "Delete User", description = "Menghapus pengguna berdasarkan ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable String id) {
        try {
            userService.deleteUser(id);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User ID " + id + " tidak ditemukan");
        }
    }
}