package org.azurtian.hms.framework.security;

import org.azurtian.hms.common.exception.UnauthenticatedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUserContext {
    private CurrentUserContext() {
    }

    public static CurrentUser required() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof HmsUserDetails details)) {
            throw new UnauthenticatedException("Authentication required");
        }
        return details.currentUser();
    }

    public static Long requiredUserId() {
        return required().id();
    }
}
