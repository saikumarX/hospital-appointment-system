package com.hospital.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Web filter that runs for EVERY request going through the gateway.
 *
 * PRE-processing:
 *   1. /auth/** is public (register, login).
 *   2. Every other request needs "Authorization: Bearer <token>".
 *   3. The token is validated (signature + expiry).
 *   4. Role rules: only ADMIN can add/delete doctors and see all appointments.
 *   5. The user's id, name and role are added as headers for the services.
 * POST-processing:
 *   6. Logs the method, path and response status.
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // 1. Public APIs (and CORS pre-flight requests)
        if (HttpMethod.OPTIONS.equals(method) || path.startsWith("/auth/")) {
            return chain.filter(exchange);
        }

        // 2. Token must be present
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Please login first (missing token)");
        }

        // 3. Token must be valid
        Claims claims;
        try {
            claims = jwtUtil.validateAndGetClaims(authHeader.substring(7));
        } catch (JwtException | IllegalArgumentException ex) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Your session is invalid or expired. Please login again");
        }

        String userId = String.valueOf(claims.get("userId"));
        String name = String.valueOf(claims.get("name"));
        String role = String.valueOf(claims.get("role"));

        // 4. Role rules (security in ONE place)
        if (isAdminOnly(method, path) && !"ADMIN".equals(role)) {
            return reject(exchange, HttpStatus.FORBIDDEN, "Only ADMIN can do this");
        }

        // 5. Pass user details to the services. Remove any X-User-* headers the client sent,
        //    so nobody can pretend to be another user.
        ServerHttpRequest securedRequest = request.mutate()
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Name");
                    headers.remove("X-User-Role");
                    headers.set("X-User-Id", userId);
                    headers.set("X-User-Name", URLEncoder.encode(name, StandardCharsets.UTF_8));
                    headers.set("X-User-Role", role);
                })
                .build();

        // 6. POST-processing: runs after the service has answered
        return chain.filter(exchange.mutate().request(securedRequest).build())
                .then(Mono.fromRunnable(() ->
                        System.out.println("[Gateway] " + method + " " + path + " -> "
                                + exchange.getResponse().getStatusCode())));
    }

    private boolean isAdminOnly(HttpMethod method, String path) {
        boolean changesDoctors = path.startsWith("/doctors") && !HttpMethod.GET.equals(method);
        boolean listsAllAppointments = path.equals("/appointments") && HttpMethod.GET.equals(method);
        return changesDoctors || listsAllAppointments;
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":" + status.value() + ",\"message\":\"" + message + "\"}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return -1;   // run before the other gateway filters
    }
}
