package com.gateway.config;


import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class RouteRoleConfig {

    private final Map<String, List<String>> roleMap = Map.of(
            "/admin/**", List.of("ADMIN"),
            "/products/**", List.of("USER", "ADMIN"),
            "/orders/**", List.of("USER", "ADMIN")
    );

    public List<String> getAllowedRoles(String path) {
        return roleMap.entrySet().stream()
                .filter(entry -> pathMatcher(entry.getKey(), path))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private boolean pathMatcher(String pattern, String path) {
        return new org.springframework.util.AntPathMatcher().match(pattern, path);
    }
}