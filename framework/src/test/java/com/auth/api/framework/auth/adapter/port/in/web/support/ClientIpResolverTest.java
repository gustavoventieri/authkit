package com.auth.api.framework.auth.adapter.port.in.web.support;

import com.auth.api.framework.shared.config.edge.EdgeProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientIpResolverTest {

    private static final String SECRET = "edge-secret";
    private static final String CONNECTION_IP = "104.22.182.68";

    private final ClientIpResolver enabled = new ClientIpResolver(new EdgeProperties(SECRET));
    private final ClientIpResolver disabled = new ClientIpResolver(new EdgeProperties(""));

    private static MockHttpServletRequest request(String edgeAuth, String clientIp) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(CONNECTION_IP);
        if (edgeAuth != null) request.addHeader("X-Edge-Auth", edgeAuth);
        if (clientIp != null) request.addHeader("CF-Connecting-IP", clientIp);
        return request;
    }

    @Test
    void usesTheCloudflareClientIpWhenTheEdgeSecretMatches() {
        assertEquals("186.212.18.186", enabled.ip(request(SECRET, "186.212.18.186")));
        assertEquals("2804:14c:65a1::1", enabled.ip(request(SECRET, "2804:14c:65a1::1")));
    }

    @Test
    void ignoresTheClientIpHeaderWithoutTheRightSecret() {
        assertEquals(CONNECTION_IP, enabled.ip(request(null, "1.2.3.4")));
        assertEquals(CONNECTION_IP, enabled.ip(request("wrong", "1.2.3.4")));
    }

    @Test
    void ignoresEverythingWhenTheFeatureIsOff() {
        assertEquals(CONNECTION_IP, disabled.ip(request("", "1.2.3.4")));
        assertEquals(CONNECTION_IP, disabled.ip(request(SECRET, "1.2.3.4")));
    }

    @Test
    void acceptsOnlyIpLiteralsInTheClientIpHeader() {
        assertEquals(CONNECTION_IP, enabled.ip(request(SECRET, "example.com")));
        assertEquals(CONNECTION_IP, enabled.ip(request(SECRET, "cafe")));
        assertEquals(CONNECTION_IP, enabled.ip(request(SECRET, "1.2.3.4, 5.6.7.8")));
        assertEquals(CONNECTION_IP, enabled.ip(request(SECRET, "")));
    }

    @Test
    void ignoresAForwardedForHeaderSentByTheClient() {
        MockHttpServletRequest request = request(null, null);
        request.addHeader("X-Forwarded-For", "1.2.3.4");

        assertEquals(CONNECTION_IP, enabled.ip(request));
    }
}
