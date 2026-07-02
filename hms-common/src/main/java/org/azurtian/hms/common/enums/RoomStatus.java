package org.azurtian.hms.common.enums;

import java.util.EnumSet;
import java.util.Set;

public enum RoomStatus {
    VACANT_CLEAN,
    VACANT_DIRTY,
    OCCUPIED,
    OCCUPIED_DIRTY,
    CLEANING,
    MAINTENANCE,
    OUT_OF_SERVICE,
    RESERVED;

    public boolean canTransitionTo(RoomStatus next, boolean maintenanceOverride) {
        if (this == next) {
            return true;
        }
        if (this == OUT_OF_SERVICE && !maintenanceOverride) {
            return next == MAINTENANCE;
        }
        return allowedTargets(this).contains(next);
    }

    private static Set<RoomStatus> allowedTargets(RoomStatus status) {
        return switch (status) {
            case VACANT_CLEAN -> EnumSet.of(OCCUPIED, RESERVED, VACANT_DIRTY, MAINTENANCE, OUT_OF_SERVICE);
            case VACANT_DIRTY -> EnumSet.of(CLEANING, MAINTENANCE, OUT_OF_SERVICE);
            case OCCUPIED -> EnumSet.of(OCCUPIED_DIRTY, VACANT_DIRTY, MAINTENANCE);
            case OCCUPIED_DIRTY -> EnumSet.of(VACANT_DIRTY, MAINTENANCE);
            case CLEANING -> EnumSet.of(VACANT_CLEAN, VACANT_DIRTY, MAINTENANCE);
            case MAINTENANCE -> EnumSet.of(VACANT_DIRTY, OUT_OF_SERVICE, VACANT_CLEAN);
            case OUT_OF_SERVICE -> EnumSet.of(MAINTENANCE);
            case RESERVED -> EnumSet.of(VACANT_CLEAN, OCCUPIED, VACANT_DIRTY);
        };
    }
}
