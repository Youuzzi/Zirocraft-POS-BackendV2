package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public boolean verifySupervisorPin(String pin) {
        Long storeId = StoreContext.getStoreId();

        log.info(
                "[SECURITY] Supervisor Override Attempt in Store: {}",
                storeId
        );

        boolean isValid = userRepository.verifySupervisor(pin, storeId);

        if (isValid) {
            log.info("[SECURITY] Supervisor Override SUCCESS.");
        } else {
            log.warn(
                    "[SECURITY] Supervisor Override FAILED - Invalid PIN or Insufficient Role."
            );
        }

        return isValid;
    }
}
