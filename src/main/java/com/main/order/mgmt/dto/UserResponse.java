package com.main.order.mgmt.dto;

import java.time.Instant;
import java.util.Set;


public record UserResponse(
        Long id,
        String username,
        boolean enabled,
        Instant createdAt,
        Set<String> roles
) {}
