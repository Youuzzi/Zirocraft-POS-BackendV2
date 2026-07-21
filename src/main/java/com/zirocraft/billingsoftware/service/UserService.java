package com.zirocraft.billingsoftware.service;

import com.zirocraft.billingsoftware.io.UserRequest;
import com.zirocraft.billingsoftware.io.UserResponse;
import com.zirocraft.billingsoftware.io.PaginatedResponse;

public interface UserService {
    UserResponse createUser(UserRequest request);
    String getUserRole(String email);

    // UBAH BARIS INI: Gunakan Pagination
    PaginatedResponse<UserResponse> readUsers(int page, int size);

    void deleteUser(String id);
}