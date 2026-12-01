package com.zirocraft.billingsoftware;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zirocraft.billingsoftware.entity.UserEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserEntitySerializationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void omitsAuthenticationAndAccountSecurityMetadataFromJson() throws Exception {
        UserEntity user = UserEntity.builder()
                .email("cashier@example.test")
                .name("Cashier")
                .phone("+62000000000")
                .emailVerifiedAt(100L)
                .passwordChangedAt(200L)
                .lastLogin(300L)
                .failedLoginCount(4)
                .lockedUntil(500L)
                .deletedAt(0L)
                .build();

        String json = objectMapper.writeValueAsString(user);

        assertThat(json)
                .contains("\"email\":\"cashier@example.test\"")
                .contains("\"name\":\"Cashier\"")
                .doesNotContain("password")
                .doesNotContain("emailVerifiedAt")
                .doesNotContain("passwordChangedAt")
                .doesNotContain("lastLogin")
                .doesNotContain("failedLoginCount")
                .doesNotContain("lockedUntil")
                .doesNotContain("deletedAt");
    }
}
