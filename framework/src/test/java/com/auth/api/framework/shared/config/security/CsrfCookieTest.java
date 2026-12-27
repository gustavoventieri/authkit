package com.auth.api.framework.shared.config.security;

import com.auth.api.framework.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

class CsrfCookieTest {

    @Nested
    @SpringBootTest(properties = {"BLACK_LIST_ENABLED=false", "COOKIE_DOMAIN="})
    @AutoConfigureMockMvc
    @Import(TestcontainersConfiguration.class)
    class WithoutDomain {

        @Autowired
        MockMvc mockMvc;

        @Test
        void xsrfCookieIsReadableByTheWholeSite() throws Exception {
            // Com o context path /api/v1 o padrão seria Path=/api/v1, ilegível para o front
            mockMvc.perform(get("/api/v1/actuator/health").contextPath("/api/v1"))
                    .andExpect(header().string("Set-Cookie", allOf(
                            startsWith("XSRF-TOKEN="),
                            matchesPattern(".*Path=/(;.*)?$"),
                            not(containsString("Domain=")),
                            not(containsString("HttpOnly")))));
        }
    }

    @Nested
    @SpringBootTest(properties = {"BLACK_LIST_ENABLED=false", "COOKIE_DOMAIN=example.com"})
    @AutoConfigureMockMvc
    @Import(TestcontainersConfiguration.class)
    class WithDomain {

        @Autowired
        MockMvc mockMvc;

        @Test
        void xsrfCookieIsSharedWithTheParentDomain() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(header().string("Set-Cookie", allOf(
                            matchesPattern(".*Path=/(;.*)?$"),
                            containsString("Domain=example.com"))));
        }
    }
}
