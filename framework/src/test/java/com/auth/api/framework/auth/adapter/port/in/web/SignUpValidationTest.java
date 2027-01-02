package com.auth.api.framework.auth.adapter.port.in.web;

import com.auth.api.framework.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Antes destes limites, os dois casos chegavam ao BCrypt / ao banco e respondiam 500. */
@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Disabled("Public sign up is disabled: accounts are created by an admin (POST /admin/users)")
class SignUpValidationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void passwordAbove72BytesIsAValidationError() throws Exception {
        signUp("jane@example.com", "Aa1!" + "é".repeat(40)).andExpect(status().isBadRequest());
    }

    @Test
    void emailAbove255CharactersIsAValidationError() throws Exception {
        signUp("a".repeat(250) + "@example.com", "Correct-Horse-1").andExpect(status().isBadRequest());
    }

    private org.springframework.test.web.servlet.ResultActions signUp(String email, String password) throws Exception {
        String body = """
                {"name": "Jane Doe", "email": "%s", "password": "%s"}
                """.formatted(email, password);
        return mockMvc.perform(post("/auth/sign-up").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
