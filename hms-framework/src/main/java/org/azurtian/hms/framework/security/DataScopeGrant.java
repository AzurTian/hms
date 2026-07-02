package org.azurtian.hms.framework.security;

public record DataScopeGrant(Long hotelId, Long buildingId, Long floorId) {
    public boolean allows(Long targetHotelId, Long targetBuildingId, Long targetFloorId) {
        return matches(hotelId, targetHotelId) && matches(buildingId, targetBuildingId) && matches(floorId, targetFloorId);
    }

    private boolean matches(Long grant, Long target) {
        return grant == null || target == null || grant.equals(target);
    }
}
