package org.azurtian.hms.framework.security;

import org.azurtian.hms.common.exception.ForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class PermissionGuard {
    public void require(String permission) {
        if (!CurrentUserContext.required().hasPermission(permission)) {
            throw new ForbiddenException("Missing permission: " + permission);
        }
    }
}
