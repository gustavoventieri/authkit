package com.auth.api.framework.auth.adapter.port.in.web.support;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientRequestInfoTest {

    @Test
    void ignoresAForwardedForHeaderSentByTheClient() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.10");
        request.addHeader("X-Forwarded-For", "1.2.3.4");

        assertEquals("203.0.113.10", ClientRequestInfo.ip(request));
    }
}
