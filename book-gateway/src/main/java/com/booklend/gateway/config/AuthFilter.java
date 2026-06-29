package com.booklend.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class AuthFilter implements GlobalFilter, Ordered {

    private static final String SECRET = "book-lending-cloud-jwt-secret-key-2026-very-long";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    private static final List<String> NO_AUTH = List.of(
            "/api/user/login", "/api/user/wx-login", "/api/user/register",
            "/admin", "/admin/", "/admin/login", "/admin/index.html", "/admin/assets", "/admin/favicon.ico"
    );
    private static final List<String> STATIC_EXT = List.of(".css",".js",".png",".jpg",".ico",".svg",".woff",".ttf",".map",".ico");
    private static final List<String> GET_PUBLIC = List.of(
            "/api/book/list", "/api/book/detail", "/api/book/search",
            "/api/book/banner", "/api/book/announcement", "/api/book/rules", "/api/book/comment/list",
            "/api/discuss/topic/list", "/api/discuss/topic/detail", "/api/discuss/comment/list"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        // 静态资源（仅白名单扩展名放行）
        if (STATIC_EXT.stream().anyMatch(path::endsWith)) return chain.filter(exchange);

        // 尝试解析 token（公开接口也可能有登录态）
        ServerHttpRequest enhanced = tryEnhance(request);

        // 完全免鉴权
        if (anyMatch(NO_AUTH, path)) return chain.filter(exchange.mutate().request(enhanced).build());
        // GET 公开读
        if ("GET".equalsIgnoreCase(method) && anyMatch(GET_PUBLIC, path))
            return chain.filter(exchange.mutate().request(enhanced).build());

        // 鉴权：必须有 token 且解析成功，否则拒绝
        if (enhanced == request) {
            return fail(exchange, "未登录，请先登录");
        }
        return chain.filter(exchange.mutate().request(enhanced).build());
    }

    /** 尝试从请求中提取 JWT 并设置 X-User-Id / X-Admin-Id */
    private ServerHttpRequest tryEnhance(ServerHttpRequest request) {
        String token = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (token == null || token.isBlank()) return request;
        if (token.startsWith("Bearer ")) token = token.substring(7);
        try {
            Claims claims = Jwts.parser().verifyWith(KEY).build().parseSignedClaims(token).getPayload();
            ServerHttpRequest.Builder b = request.mutate();
            Object uid = claims.get("userId");
            Object aid = claims.get("adminId");
            if (uid != null) b.header("X-User-Id", String.valueOf(uid));
            if (aid != null) b.header("X-Admin-Id", String.valueOf(aid));
            return b.build();
        } catch (JwtException e) {
            return request;
        }
    }

    private boolean anyMatch(List<String> list, String path) {
        return list.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> fail(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":401,\"message\":\"" + msg + "\",\"data\":null}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() { return -100; }
}
