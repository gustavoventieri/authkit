package com.auth.api.framework.auth.adapter.port.in.web;

import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.support.TestUsers;
import com.auth.api.framework.support.TestcontainersConfiguration;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Com o envio em segundo plano, "esqueci a senha" responde no mesmo tempo exista a conta ou não:
 * o servidor SMTP daqui aceita a conexão e nunca responde, então um envio na requisição a travaria.
 */
@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ForgotPasswordTimingTest {

    private static final ServerSocket SILENT_SMTP = startSilentSmtp();
    private static final List<Socket> HELD = new CopyOnWriteArrayList<>();

    @DynamicPropertySource
    static void silentSmtp(DynamicPropertyRegistry registry) {
        registry.add("app.email.smtp.port", SILENT_SMTP::getLocalPort);
    }

    @AfterAll
    static void stopSilentSmtp() throws IOException {
        for (Socket socket : HELD) socket.close();
        SILENT_SMTP.close();
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    SpringUserDataRepository users;

    @Autowired
    SpringRoleDataRepository roles;

    @Test
    void respondsRightAwayWhetherOrNotTheAccountExists() throws Exception {
        String existing = TestUsers.create(users, roles) + "@example.com";

        long existingMs = forgotPassword(existing);
        long unknownMs = forgotPassword("nobody-" + System.nanoTime() + "@example.com");

        // Sem o envio assíncrono, a conta existente esperaria o timeout do SMTP (15s)
        assertThat(existingMs).isLessThan(2_000);
        assertThat(unknownMs).isLessThan(2_000);
    }

    private long forgotPassword(String email) throws Exception {
        long start = System.nanoTime();
        mockMvc.perform(post("/auth/password/forgot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\"}".formatted(email)))
                .andExpect(status().isOk());
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static ServerSocket startSilentSmtp() {
        try {
            ServerSocket server = new ServerSocket(0);
            Thread.ofVirtual().start(() -> {
                while (!server.isClosed()) {
                    try {
                        HELD.add(server.accept());
                    } catch (IOException closed) {
                        return;
                    }
                }
            });
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
