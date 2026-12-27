package com.auth.api.core.auth.application.service.refreshToken;

import com.auth.api.core.auth.application.dto.response.SessionResponse;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.auth.api.core.support.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListSessionsServiceTest {

    @Test
    void flagsTheSessionMakingTheRequestAsCurrent() {
        RefreshTokenPersistencePort refreshTokens = mock(RefreshTokenPersistencePort.class);
        when(refreshTokens.findActiveByUserId(USER_ID)).thenReturn(List.of(
                activeSession(),
                activeSession().toBuilder().publicId("session-2").device("phone").build()
        ));

        List<SessionResponse> sessions = new ListSessionsService(refreshTokens).execute(USER_ID, "session-2");

        assertEquals(2, sessions.size());
        assertEquals(SESSION_ID, sessions.get(0).sessionId());
        assertFalse(sessions.get(0).current());
        assertEquals("phone", sessions.get(1).device());
        assertTrue(sessions.get(1).current());
    }
}
