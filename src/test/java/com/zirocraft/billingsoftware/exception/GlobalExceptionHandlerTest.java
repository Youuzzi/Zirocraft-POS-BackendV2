package com.zirocraft.billingsoftware.exception;

import com.zirocraft.billingsoftware.io.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void unexpectedRuntimeExceptionIsInternalErrorWithoutInternalDetail() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/shifts/close");

        ResponseEntity<ApiErrorResponse> r = handler.handleRuntimeException(
                new NullPointerException("detail internal rahasia"), req);

        assertThat(r.getStatusCode().value()).isEqualTo(500);
        assertThat(r.getBody().getMessage()).doesNotContain("detail internal rahasia");
    }

    @Test
    void businessExceptionIsBadRequestWithItsOwnMessage() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/orders/pay/1");

        ResponseEntity<ApiErrorResponse> r = handler.handleBusinessException(
                new BusinessException("Nota sudah lunas."), req);

        assertThat(r.getStatusCode().value()).isEqualTo(400);
        assertThat(r.getBody().getMessage()).isEqualTo("Nota sudah lunas.");
    }
}