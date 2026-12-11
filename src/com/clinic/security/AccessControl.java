package com.clinic.security;

import com.clinic.model.User;
import com.clinic.model.UserRole;

import java.util.Arrays;

public final class AccessControl {
    private AccessControl() {}

    public static void requireAnyRole(UserRole... allowedRoles) {
        User user = SessionContext.getCurrentUser();
        if (user == null) {
            throw new SecurityException("Authentication required. Please log in.");
        }
        for (UserRole role : allowedRoles) {
            if (user.getRole() == role) {
                return;
            }
        }
        throw new SecurityException(
                "Access denied for role " + user.getRole() +
                ". Required: " + Arrays.toString(allowedRoles)
        );
    }

    public static boolean hasRole(UserRole... roles) {
        User user = SessionContext.getCurrentUser();
        if (user == null) {
            return false;
        }
        for (UserRole r : roles) {
            if (user.getRole() == r) {
                return true;
            }
        }
        return false;
    }
}
