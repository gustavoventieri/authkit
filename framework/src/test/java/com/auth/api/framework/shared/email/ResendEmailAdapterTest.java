package com.auth.api.framework.shared.email;

import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailSendException;
import com.auth.api.framework.shared.email.config.ResendEmailProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ResendEmailAdapterTest {

    private static final EmailMessage MESSAGE = new EmailMessage("jane@example.com", "Verify your account", "<p>482913</p>");

    private MockRestServiceServer server;
    private ResendEmailAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new ResendEmailAdapter(new ResendEmailProperties("re_test_key", "Olimpo <no-reply@example.com>"), builder);
    }

    @Test
    void sendsTheEmailToTheResendApi() {
        server.expect(requestTo(ResendEmailAdapter.API_URL + "/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer re_test_key"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"from": "Olimpo <no-reply@example.com>", "to": ["jane@example.com"],
                         "subject": "Verify your account", "html": "<p>482913</p>"}
                        """))
                .andRespond(withSuccess("{\"id\":\"49a3999c\"}", MediaType.APPLICATION_JSON));

        adapter.send(MESSAGE);

        server.verify();
    }

    @Test
    void rejectedEmailBecomesAnEmailSendExceptionWithTheReason() {
        server.expect(requestTo(ResendEmailAdapter.API_URL + "/emails"))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"name\":\"validation_error\",\"message\":\"The example.com domain is not verified.\"}"));

        assertThatThrownBy(() -> adapter.send(MESSAGE))
                .isInstanceOf(EmailSendException.class)
                .hasMessageContaining("422")
                .hasMessageContaining("domain is not verified")
                .satisfies(error -> assertThat(error.getMessage()).doesNotContain("re_test_key"));
    }

    @Test
    void propertiesNeverPrintTheApiKey() {
        assertThat(new ResendEmailProperties("re_secret", "a@example.com").toString()).doesNotContain("re_secret");
    }
}
