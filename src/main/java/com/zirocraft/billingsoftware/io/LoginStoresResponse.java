package com.zirocraft.billingsoftware.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** Respons langkah 1 login: daftar toko yang bisa diakses dan selection token. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginStoresResponse {

    private String selectionToken;
    private long expiresIn;
    private List<StoreOption> stores;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoreOption {
        private Long storeId;
        private String storeName;
        private String role;
    }
}