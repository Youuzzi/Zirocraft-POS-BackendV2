package com.zirocraft.billingsoftware.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String status;
    private String lastLogin;
    private String createdAt;
    private String updatedAt;
}