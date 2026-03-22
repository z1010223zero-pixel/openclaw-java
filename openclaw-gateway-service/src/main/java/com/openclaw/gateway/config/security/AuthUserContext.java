package com.openclaw.gateway.config.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Authenticated user context for request processing
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserContext {

    /**
     * User ID
     */
    private String userId;

    /**
     * Username
     */
    private String username;

    /**
     * User roles
     */
    private Set<String> roles;

    /**
     * User permissions
     */
    private Set<String> permissions;

    /**
     * Token ID (for revocation check)
     */
    private String tokenId;

    /**
     * Whether user is admin
     */
    private boolean admin;

    /**
     * Client IP
     */
    private String clientIp;

    /**
     * Check if user has specific role
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    /**
     * Check if user has specific permission
     */
    public boolean hasPermission(String permission) {
        return permissions != null && permissions.contains(permission);
    }
}