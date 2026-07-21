package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.TenantConfig;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl {

    private final UserRepository userRepository;

    public boolean verifySupervisorPin(String pin) {
        // FIX: storeId sekarang adalah Long (BIGINT di DB v9.0)
        Long storeId = TenantConfig.getStoreId();

        log.info("[SECURITY] Supervisor Override Attempt in Store: {}", storeId);

        boolean isValid = userRepository.verifySupervisor(pin, storeId);

        if (isValid) {
            log.info("[SECURITY] Supervisor Override SUCCESS.");
        } else {
            log.warn("[SECURITY] Supervisor Override FAILED - Invalid PIN or Insufficient Role.");
        }

        return isValid;
    }
}