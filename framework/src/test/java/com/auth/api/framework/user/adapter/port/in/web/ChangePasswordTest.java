package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.auth.application.port.in.password.ComparePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ChangePasswordTest {

    private static final String CURRENT = "Correct-Horse-1";
    private static final String NEW = "Brand-New-Pass-2";

    @Autowired MockMvc mockMvc;
    @Autowired SpringUserDataRepository users;
    @Autowired SpringRoleDataRepository roles;
    @Autowired HashPasswordUseCase hashPassword;
    @Autowired ComparePasswordUseCase comparePassword;
    @Autowired RefreshTokenPersistencePort refreshTokens;

    private String userId;

    @BeforeEach
    void createUserWithTwoSessions() {
        userId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        users.save(UserEntity.builder()
                .id(userId).name("Jane Doe").email(userId + "@example.com").password(hashPassword.execute(CURRENT))
                .role(roles.findByName(RoleDomain.USER).orElseThrow())
                .verified(true).active(true).mfaStatus(MfaStatus.ENABLED).createdAt(now).updatedAt(now)
                .build());
        for (int i = 0; i < 2; i++) {
            refreshTokens.save(RefreshTokenDomain.create(userId, UUID.randomUUID().toString(), "127.0.0.1", "test", Duration.ofDays(30)));
        }
    }

    @Test
    void changesThePasswordAndSignsOutEverySession() throws Exception {
        change(CURRENT, NEW)
                .andExpect(status().isOk())
                .andExpect(header().stringValues("Set-Cookie", hasItem(startsWith("access_token=;"))))
                .andExpect(header().stringValues("Set-Cookie", hasItem(startsWith("refresh_token=;"))));

        String hash = users.findById(userId).orElseThrow().getPassword();
        assertThat(comparePassword.execute(NEW, hash)).isTrue();
        assertThat(comparePassword.execute(CURRENT, hash)).isFalse();
        assertThat(refreshTokens.findActiveByUserId(userId)).isEmpty();
    }

    @Test
    void wrongCurrentPasswordChangesNothing() throws Exception {
        change("Wrong-Pass-9", NEW)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));

        assertThat(comparePassword.execute(CURRENT, users.findById(userId).orElseThrow().getPassword())).isTrue();
        assertThat(refreshTokens.findActiveByUserId(userId)).hasSize(2);
    }

    @Test
    void newPasswordMustDifferFromTheCurrentOne() throws Exception {
        change(CURRENT, CURRENT)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("New password must be different from the current one"));
    }

    @Test
    void newPasswordFollowsThePasswordPolicy() throws Exception {
        change(CURRENT, "weak").andExpect(status().isBadRequest());
        change(CURRENT, "Aa1!" + "é".repeat(40)).andExpect(status().isBadRequest());
        change(CURRENT, "Correct-Horse-1😀").andExpect(status().isBadRequest());
        assertThat(refreshTokens.findActiveByUserId(userId)).hasSize(2);
    }

    @Test
    void requiresAuthenticationAndCsrf() throws Exception {
        mockMvc.perform(post("/me/password").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body(CURRENT, NEW)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/me/password").with(user(userId)).contentType(MediaType.APPLICATION_JSON).content(body(CURRENT, NEW)))
                .andExpect(status().isForbidden());
    }

    private ResultActions change(String current, String next) throws Exception {
        return mockMvc.perform(post("/me/password")
                .with(user(userId)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(current, next)));
    }

    private static String body(String current, String next) {
        return "{\"currentPassword\": \"%s\", \"newPassword\": \"%s\"}".formatted(current, next);
    }
}
