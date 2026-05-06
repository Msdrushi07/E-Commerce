package com.gateway.filter;


import com.gateway.jwt.jwtService;
import com.gateway.config.RouteRoleConfig;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private RouteValidator validator;

    @Autowired
    private jwtService jwtUtil;

    @Autowired
    private RouteRoleConfig routeRoleConfig;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {

        return (exchange, chain) -> {

            // ✅ Skip authentication for public routes
            if (!validator.isSecured.test(exchange.getRequest())) {
                return chain.filter(exchange);
            }

            HttpHeaders headers = exchange.getRequest().getHeaders();

            // ✅ Check Authorization header
            if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
                return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Invalid Authorization Header", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            // ✅ Reactive JWT parsing
            return Mono.fromCallable(() -> jwtUtil.extractAllClaims(token))
                    .subscribeOn(Schedulers.boundedElastic())
                    .flatMap(claims -> handleAuthorization(exchange, chain, claims))
                    .onErrorResume(ex ->
                            onError(exchange, "Unauthorized: " + ex.getMessage(), HttpStatus.UNAUTHORIZED)
                    );
        };
    }

    // 🔥 Core logic: Authentication + Authorization
    private Mono<Void> handleAuthorization(ServerWebExchange exchange,
                                           org.springframework.cloud.gateway.filter.GatewayFilterChain chain,
                                           Claims claims) {

        String username = claims.getSubject();
        List<String> roles = claims.get("roles", List.class);

        if (username == null) {
            return onError(exchange, "Invalid Token", HttpStatus.UNAUTHORIZED);
        }

        if (roles == null || roles.isEmpty()) {
            return onError(exchange, "No roles found", HttpStatus.FORBIDDEN);
        }

        // ✅ Coarse-grained authorization
        String path = exchange.getRequest().getURI().getPath();
        List<String> allowedRoles = routeRoleConfig.getAllowedRoles(path);

        if (allowedRoles != null) {
            boolean hasAccess = roles.stream().anyMatch(allowedRoles::contains);

            if (!hasAccess) {
                return onError(exchange, "Access Denied", HttpStatus.FORBIDDEN);
            }
        }

        // ✅ Convert roles → authorities
        List<GrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(username, null, authorities);

        // ✅ Pass user info to downstream services
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(r -> r
                        .header("X-User-Name", username)
                        .header("X-User-Roles", String.join(",", roles))
                )
                .build();

        return chain.filter(mutatedExchange)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
    }

    // ✅ Error handler
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);

        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    public static class Config {
    }
}
//import com.gateway.config.RouteRoleConfig;
//import com.gateway.jwt.jwtService;
//import io.jsonwebtoken.Claims;
//
//
//import org.slf4j.Logger;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.core.io.buffer.DataBuffer;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.ReactiveSecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//import reactor.core.scheduler.Schedulers;
//
//import java.nio.charset.StandardCharsets;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Component
//public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {
//
//    @Autowired
//    private RouteValidator validator;
//
//    @Autowired
//    private jwtService jwtUtil;
//    
//    @Autowired
//    private RouteRoleConfig routeRoleConfig;
//
//    public AuthenticationFilter() {
//        super(Config.class);
//    }
//
//    @Override
//    public GatewayFilter apply(Config config) {
//
//        return (exchange, chain) -> {
//
//            // Skip authentication for public routes
//            if (!validator.isSecured.test(exchange.getRequest())) {
//                return chain.filter(exchange);
//            }
//
//            HttpHeaders headers = exchange.getRequest().getHeaders();
//
//            // Validate Authorization header
//            if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
//           //     log.warn("Missing Authorization header for request: {}", exchange.getRequest().getURI());
//                return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
//            }
//
//            String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
//
//            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//       //         log.warn("Invalid Authorization header format");
//                return onError(exchange, "Invalid Authorization Header", HttpStatus.UNAUTHORIZED);
//            }
//
//            String token = authHeader.substring(7);
//
//            // Reactive handling for token validation
//            return Mono.fromCallable(() -> jwtUtil.extractAllClaims(token))
//                    .subscribeOn(Schedulers.boundedElastic())
//                    .flatMap(claims -> {
//
//                        String username = claims.getSubject();
//                        List<String> roles = claims.get("roles", List.class);
//
//                        if (username == null) {
//               //             log.error("JWT token does not contain username");
//                            return onError(exchange, "Invalid Token", HttpStatus.UNAUTHORIZED);
//                        }
//
//                        // Convert roles to authorities
//                        List<GrantedAuthority> authorities = roles != null
//                                ? roles.stream()
//                                .map(SimpleGrantedAuthority::new)
//                                .collect(Collectors.toList())
//                                : List.of();
//
//                        UsernamePasswordAuthenticationToken auth =
//                                new UsernamePasswordAuthenticationToken(username, null, authorities);
//
//                        // Add headers for downstream services
//                        ServerWebExchange mutatedExchange = exchange.mutate()
//                                .request(r -> r
//                                        .header("X-User-Name", username)
//                                        .header("X-User-Roles", String.join(",", roles != null ? roles : List.of()))
//                                )
//                                .build();
//
//          //              log.info("Authenticated user: {}", username);
//
//                        return chain.filter(mutatedExchange)
//                                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
//                    })
//                    .onErrorResume(ex -> {
//           //             log.error("JWT validation failed: {}", ex.getMessage());
//                        return onError(exchange, "Unauthorized", HttpStatus.UNAUTHORIZED);
//                    });
//        };
//    }
//
//    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
//        exchange.getResponse().setStatusCode(status);
//
//        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
//        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
//
//        return exchange.getResponse().writeWith(Mono.just(buffer));
//    }
//
//    public static class Config {
//    }
//}