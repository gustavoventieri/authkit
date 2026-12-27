package com.auth.api.framework.shared.config.security;

import com.auth.api.framework.support.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LogoutWithoutAccessTokenTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void logoutOnlyNeedsTheRefreshTokenAndAlwaysClearsTheCookies() throws Exception {
        // Sem access token: antes respondia 401 e o usuário parado há mais de 5 min não saía
        mockMvc.perform(post("/sessions/logout").cookie(new Cookie("refresh_token", "unknown")))
                .andExpect(status().isBadRequest())
                .andExpect(header().stringValues("Set-Cookie", hasItem(startsWith("refresh_token=;"))));
    }
}
