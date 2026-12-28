package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.support.TestcontainersConfiguration;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import com.auth.api.framework.user.adapter.port.out.persistence.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AdminUserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    SpringUserDataRepository users;

    @Autowired
    SpringRoleDataRepository roles;

    /** Marca única por teste: a busca não esbarra em usuários criados por outros testes. */
    private String tag;

    @BeforeEach
    void setUp() {
        tag = "t" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void onlyAdminsCanList() throws Exception {
        mockMvc.perform(get("/admin/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/admin/users").with(user("u1").roles(RoleDomain.USER))).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users").with(user("a1").roles(RoleDomain.ADMIN))).andExpect(status().isOk());
    }

    @Test
    void listsNewestFirstWithPagination() throws Exception {
        LocalDateTime base = LocalDateTime.now().minusDays(1);
        save("Old " + tag, tag + "-old@example.com", base);
        save("Middle " + tag, tag + "-middle@example.com", base.plusMinutes(1));
        save("New " + tag, tag + "-new@example.com", base.plusMinutes(2));

        mockMvc.perform(admin("/admin/users?search=" + tag + "&page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[*].email").value(contains(tag + "-new@example.com", tag + "-middle@example.com")))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(2))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.items[0].role").value(RoleDomain.USER))
                .andExpect(jsonPath("$.data.items[0].mfaStatus").value("ENABLED"))
                .andExpect(jsonPath("$.data.items[0].password").doesNotExist());

        mockMvc.perform(admin("/admin/users?search=" + tag + "&page=1&size=2"))
                .andExpect(jsonPath("$.data.items[*].email").value(contains(tag + "-old@example.com")));
    }

    @Test
    void searchesByNameOrEmailIgnoringCase() throws Exception {
        save("Maria " + tag.toUpperCase(), "maria-" + tag + "@example.com", LocalDateTime.now());
        save("Someone Else", "someone-" + tag + "@EXAMPLE.com", LocalDateTime.now());

        mockMvc.perform(admin("/admin/users?search=MARIA " + tag))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[0].email").value("maria-" + tag + "@example.com"));

        mockMvc.perform(admin("/admin/users?search=someone-" + tag.toUpperCase()))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void wildcardsInTheSearchAreLiteral() throws Exception {
        save("Promo 50%_off " + tag, tag + "-promo@example.com", LocalDateTime.now());
        save("Promo 50 off " + tag, tag + "-plain@example.com", LocalDateTime.now());

        mockMvc.perform(get("/admin/users").param("search", "50%_off " + tag).with(user("admin-" + tag).roles(RoleDomain.ADMIN)))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[*].email").value(hasItem(tag + "-promo@example.com")))
                .andExpect(jsonPath("$.data.items[*].email").value(not(hasItem(tag + "-plain@example.com"))));
    }

    @Test
    void rejectsInvalidPagesAndSearches() throws Exception {
        mockMvc.perform(admin("/admin/users?size=101")).andExpect(status().isBadRequest());
        mockMvc.perform(admin("/admin/users?size=0")).andExpect(status().isBadRequest());
        mockMvc.perform(admin("/admin/users?page=-1")).andExpect(status().isBadRequest());
        mockMvc.perform(admin("/admin/users?search=jane 😀")).andExpect(status().isBadRequest());
        mockMvc.perform(admin("/admin/users?search=" + "a".repeat(256))).andExpect(status().isBadRequest());
    }

    private org.springframework.test.web.servlet.RequestBuilder admin(String url) {
        return get(url).with(user("admin-" + tag).roles(RoleDomain.ADMIN));
    }

    private void save(String name, String email, LocalDateTime createdAt) {
        users.save(UserEntity.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .email(email)
                .password("hashed")
                .role(roles.findByName(RoleDomain.USER).orElseThrow())
                .verified(true)
                .active(true)
                .mfaStatus(MfaStatus.ENABLED)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build());
    }
}
