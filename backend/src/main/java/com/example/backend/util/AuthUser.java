package com.example.backend.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthUser {
    private AuthUser() {}
    public static Long id() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || a.getPrincipal() == null) return null;
        Object p = a.getPrincipal();
        if (p instanceof Long l) return l;
        if (p instanceof String s) return Long.valueOf(s);
        return null;
    }
}
