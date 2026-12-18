package com.skyzone.maintenance.security;

import com.skyzone.maintenance.domain.Role;

import java.util.UUID;

public record AuthPrincipal(UUID userId, UUID locationId, Role role) {
}
