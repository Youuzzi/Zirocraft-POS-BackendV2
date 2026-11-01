package com.zirocraft.billingsoftware.io;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Body langkah 2 login: selection token dan toko yang dipilih. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SelectStoreRequest {

    private String selectionToken;
    private Long storeId;
}