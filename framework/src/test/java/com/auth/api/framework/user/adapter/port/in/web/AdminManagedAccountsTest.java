package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.auth.application.port.in.accessToken.GenerateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.password.ComparePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.auth.adapter.dto.PasswordPolicy;
import com.auth.api.framework.auth.adapter.port.in.web.support.AuthCookieWriter;
import com.auth.api.framework.support.TestcontainersConfiguration;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import com.auth.api.framework.user.adapter.port.out.persistence.UserEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Contas criadas pelo admin, senha temporária, redefinição pelo admin e a troca obrigatória. */
@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AdminManagedAccountsTest {

    private static final ObjectMapper JSON = new ObjectMapper();

    @Autowired MockMvc mockMvc;
    @Autowired SpringUserDataRepository users;
    @Autowired SpringRoleDataRepository roles;
    @Autowired HashPasswordUseCase hashPassword;
    @Autowired ComparePasswordUseCase comparePassword;
    @Autowired RefreshTokenPersistencePort refreshTokens;
    @Autowired GenerateAccessTokenUseCase generateAccessToken;

    @Test
    void adminCreatesAVerifiedAccountWithATemporaryPassword() throws Exception {
        String email = UUID.randomUUID() + "@example.com";

        JsonNode data = create("  jane   DOE ", email, null)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.name").value("Jane Doe"))
                .andExpect(jsonPath("$.data.user.role").value(RoleDomain.USER))
                .andExpect(jsonPath("$.data.user.verified").value(true))
                .andExpect(jsonPath("$.data.user.mfaStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.user.mustChangePassword").value(true))
                .andReturn().getResponse().getContentAsString().transform(this::data);

        String temporaryPassword = data.get("temporaryPassword").asText();
        assertThat(temporaryPassword).matches(PasswordPolicy.REGEX).hasSize(20);

        UserEntity saved = users.findByEmail(email).orElseThrow();
        assertThat(saved.isMustChangePassword()).isTrue();
        assertThat(comparePassword.execute(temporaryPassword, saved.getPassword())).isTrue();
    }

    @Test
    void temporaryPasswordsAreDifferentEveryTime() throws Exception {
        String first = data(create("First Person", UUID.randomUUID() + "@example.com", null)
                .andReturn().getResponse().getContentAsString()).get("temporaryPassword").asText();
        String second = data(create("Second Person", UUID.randomUUID() + "@example.com", null)
                .andReturn().getResponse().getContentAsString()).get("temporaryPassword").asText();

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void createsTheAccountWithTheChosenRole() throws Exception {
        create("Role Person", UUID.randomUUID() + "@example.com", "admin")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.role").value(RoleDomain.ADMIN));
    }

    @Test
    void rejectsADuplicateEmailAnUnknownRoleAndBadData() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        create("Jane Doe", email, null).andExpect(status().isCreated());

        create("Other Jane", email, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email already registered"));
        create("Jane Doe", UUID.randomUUID() + "@example.com", "NO_SUCH_ROLE")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Role not found"));
        create("Jo", "not-an-email", null).andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminsCanCreateOrResetAccounts() throws Exception {
        mockMvc.perform(post("/admin/users").with(user("u1").roles(RoleDomain.USER)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Jane Doe\",\"email\":\"x@example.com\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/users/any/password/reset").with(user("u1").roles(RoleDomain.USER)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminResetSetsANewTemporaryPasswordAndSignsTheUserOut() throws Exception {
        String userId = existingUser("Correct-Horse-1", false);
        refreshTokens.save(RefreshTokenDomain.create(userId, UUID.randomUUID().toString(), "127.0.0.1", "test", Duration.ofDays(30)));

        String temporaryPassword = data(mockMvc.perform(post("/admin/users/" + userId + "/password/reset")
                        .with(user("admin-1").roles(RoleDomain.ADMIN)).with(csrf()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("temporaryPassword").asText();

        UserEntity saved = users.findById(userId).orElseThrow();
        assertThat(temporaryPassword).matches(PasswordPolicy.REGEX);
        assertThat(comparePassword.execute(temporaryPassword, saved.getPassword())).isTrue();
        assertThat(saved.isMustChangePassword()).isTrue();
        assertThat(saved.getMfaStatus()).isEqualTo(MfaStatus.ENABLED);
        assertThat(refreshTokens.findActiveByUserId(userId)).isEmpty();
    }

    @Test
    void adminsCannotResetTheirOwnPassword() throws Exception {
        String adminId = existingUser("Correct-Horse-1", false);

        mockMvc.perform(post("/admin/users/" + adminId + "/password/reset")
                        .with(user(adminId).roles(RoleDomain.ADMIN)).with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void aTemporaryPasswordOnlyAllowsSeeingYourselfAndChangingIt() throws Exception {
        String userId = existingUser("Temp-Pass-123", true);
        Cookie token = accessToken(userId, true);

        mockMvc.perform(get("/hub").cookie(token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Password change required"));
        mockMvc.perform(get("/sessions").cookie(token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/me").cookie(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mustChangePassword").value(true));

        // Senha temporária trocada: em vez de mandar entrar de novo, a API já abre uma sessão nova, sem restrição
        var result = mockMvc.perform(post("/me/password").cookie(token).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Temp-Pass-123\",\"newPassword\":\"My-Own-Pass-456\"}"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(users.findById(userId).orElseThrow().isMustChangePassword()).isFalse();
        Cookie newAccess = result.getResponse().getCookie(AuthCookieWriter.ACCESS_TOKEN_NAME);
        assertThat(newAccess).isNotNull();
        assertThat(newAccess.getValue()).isNotBlank();
        assertThat(refreshTokens.findActiveByUserId(userId)).hasSize(1);
        mockMvc.perform(get("/hub").cookie(newAccess)).andExpect(status().isOk());
    }

    @Test
    void aNormalTokenIsNotRestricted() throws Exception {
        String userId = existingUser("Correct-Horse-1", false);

        mockMvc.perform(get("/hub").cookie(accessToken(userId, false))).andExpect(status().isOk());
    }

    @Test
    void publicSignUpIsGone() throws Exception {
        // Sem a rota pública, o pedido cai na autenticação como qualquer rota protegida
        mockMvc.perform(post("/auth/sign-up").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Jane Doe\",\"email\":\"jane@example.com\",\"password\":\"Correct-Horse-1\"}"))
                .andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.ResultActions create(String name, String email, String role) throws Exception {
        String roleJson = role == null ? "" : ",\"role\":\"" + role + "\"";
        return mockMvc.perform(post("/admin/users").with(user("admin-1").roles(RoleDomain.ADMIN)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\",\"email\":\"" + email + "\"" + roleJson + "}"));
    }

    private String existingUser(String password, boolean mustChangePassword) {
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        users.save(UserEntity.builder()
                .id(id).name("Jane Doe").email(id + "@example.com").password(hashPassword.execute(password))
                .role(roles.findByName(RoleDomain.USER).orElseThrow())
                .verified(true).active(true).mfaStatus(MfaStatus.ENABLED).mustChangePassword(mustChangePassword)
                .createdAt(now).updatedAt(now)
                .build());
        return id;
    }

    /** Access token de verdade (filtro + claims), com uma sessão ativa para a claim sid. */
    private Cookie accessToken(String userId, boolean passwordChangeRequired) {
        RefreshTokenDomain session = RefreshTokenDomain.create(userId, UUID.randomUUID().toString(), "127.0.0.1", "test", Duration.ofDays(30));
        refreshTokens.save(session);
        String token = generateAccessToken.execute(userId, RoleDomain.USER, List.of(), session.publicId(), passwordChangeRequired);
        return new Cookie(AuthCookieWriter.ACCESS_TOKEN_NAME, token);
    }

    private JsonNode data(String body) {
        try {
            return JSON.readTree(body).get("data");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
