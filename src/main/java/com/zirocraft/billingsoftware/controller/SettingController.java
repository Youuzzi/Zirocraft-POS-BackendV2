package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.SettingEntity;
import com.zirocraft.billingsoftware.service.impl.SettingServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/settings")
@RequiredArgsConstructor
@Tag(name = "Settings", description = "Store settings and configuration")
public class SettingController {

    private final SettingServiceImpl settingService;

    @Operation(summary = "Get Store Settings", description = "Mendapatkan konfigurasi dan data profil toko")
    @GetMapping
    public SettingEntity getSettings() {
        return settingService.getSettings();
    }

    @Operation(summary = "Update Store Settings", description = "Memperbarui konfigurasi toko dan layout nota")
    @PutMapping
    public SettingEntity update(@RequestBody SettingEntity settings) {
        return settingService.updateSettings(settings);
    }
}