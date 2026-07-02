package org.azurtian.hms.framework.security;

import java.util.Set;

public record CurrentUser(
        Long id,
        String username,
        String displayName,
        boolean admin,
        Set<String> permissions,
        Set<DataScopeGrant> dataScopes
) {
    public boolean hasPermission(String permission) {
        return admin || permissions.contains(permission);
    }

    public boolean canAccess(Long hotelId, Long buildingId, Long floorId) {
        return admin || dataScopes.isEmpty() || dataScopes.stream().anyMatch(scope -> scope.allows(hotelId, buildingId, floorId));
    }
}
