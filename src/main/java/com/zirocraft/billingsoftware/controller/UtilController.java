package com.zirocraft.billingsoftware.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Utilities", description = "Utility endpoints - password encoding, verification")
public class UtilController {

    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "Encode Raw Password", description = "Menghasilkan hash BCrypt dari teks kata sandi murni")
    @PostMapping("/encode")
    public String encodePassword(@RequestBody Map<String, String> body) {
        String rawPassword = body.get("password");
        if (rawPassword == null || rawPassword.isEmpty()) {
            return "Error: Password tidak boleh kosong!";
        }
        return passwordEncoder.encode(rawPassword);
    }
}