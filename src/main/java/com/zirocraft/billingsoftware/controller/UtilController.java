package com.zirocraft.billingsoftware.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UtilController {

    private final PasswordEncoder passwordEncoder;

    /**
     * ALAT INTERNAL: Menghasilkan hash BCrypt yang sesuai dengan standar ZiroLogic.
     * Request Body: { "password": "yourpassword" }
     */
    @PostMapping("/encode")
    public String encodePassword(@RequestBody Map<String, String> body) {
        String rawPassword = body.get("password");
        if (rawPassword == null || rawPassword.isEmpty()) {
            return "Error: Password tidak boleh kosong!";
        }
        // Menghasilkan hash murni dari engine Spring Boot Bapak sendiri
        return passwordEncoder.encode(rawPassword);
    }
}