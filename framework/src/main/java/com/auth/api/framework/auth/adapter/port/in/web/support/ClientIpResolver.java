package com.auth.api.framework.auth.adapter.port.in.web.support;

import com.auth.api.framework.shared.config.edge.EdgeProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

/**
 * IP do cliente. Atrás da Cloudflare, a conexão chega com o IP da Cloudflare e o IP real vem no
 * CF-Connecting-IP. Esse header só é aceito quando a requisição traz o X-Edge-Auth com o segredo que
 * só a Cloudflare envia: quem acessa direto (sem passar por ela) e forja o header é ignorado.
 * <p>
 * Fora isso, vale o getRemoteAddr(): com server.forward-headers-strategy=native o Tomcat só aplica o
 * X-Forwarded-For quando ele vem de um proxy confiável.
 */
@Component
public class ClientIpResolver {

    static final String EDGE_AUTH_HEADER = "X-Edge-Auth";
    static final String CLIENT_IP_HEADER = "CF-Connecting-IP";

    private static final Pattern IPV4 = Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");
    private static final Pattern IPV6 = Pattern.compile("^[0-9a-fA-F:.]{2,45}$");

    private final EdgeProperties edgeProperties;

    public ClientIpResolver(EdgeProperties edgeProperties) {
        this.edgeProperties = edgeProperties;
    }

    public String ip(HttpServletRequest request) {
        if (edgeProperties.isEnabled() && fromEdge(request)) {
            String clientIp = request.getHeader(CLIENT_IP_HEADER);
            if (isIpLiteral(clientIp)) return clientIp.trim();
        }
        return request.getRemoteAddr();
    }

    private boolean fromEdge(HttpServletRequest request) {
        String received = request.getHeader(EDGE_AUTH_HEADER);
        if (received == null) return false;
        // Comparação em tempo constante: não revela quantos caracteres do segredo acertaram
        return MessageDigest.isEqual(
                received.getBytes(StandardCharsets.UTF_8),
                edgeProperties.authSecret().getBytes(StandardCharsets.UTF_8)
        );
    }

    /** Só aceita um endereço literal: nunca um nome, que faria uma consulta de DNS. */
    private static boolean isIpLiteral(String value) {
        if (value == null) return false;
        String candidate = value.trim();
        boolean looksLikeIp = IPV4.matcher(candidate).matches()
                || (candidate.contains(":") && IPV6.matcher(candidate).matches());
        if (!looksLikeIp) return false;
        try {
            InetAddress.getByName(candidate);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
