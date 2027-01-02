package com.auth.api.framework.access.adapter.port.in.web;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** A tag do link: uma palavra opcional para lembrar o que é o app. */
@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AdminLinkTagTest {

    @Autowired MockMvc mockMvc;

    @Test
    void savesASingleWordTag() throws Exception {
        create("\"Finance\"")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.tag").value("Finance"));
    }

    @Test
    void theTagIsOptional() throws Exception {
        create("null")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.tag").doesNotExist());
    }

    @Test
    void rejectsMoreThanOneWordOrTooLong() throws Exception {
        create("\"two words\"").andExpect(status().isBadRequest());
        create("\"" + "a".repeat(25) + "\"").andExpect(status().isBadRequest());
    }

    private ResultActions create(String tagJson) throws Exception {
        return mockMvc.perform(post("/admin/links").with(user("admin-1").roles(RoleDomain.ADMIN)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Ledger\",\"url\":\"https://ledger.example.com\",\"tag\":" + tagJson
                        + ",\"active\":true,\"roles\":[],\"permissions\":[]}"));
    }
}
