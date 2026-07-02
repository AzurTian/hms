package org.azurtian.hms.hotel.service;

import org.azurtian.hms.common.enums.RoomStatus;

public record RoomStatusEvent(
        Long roomId,
        Long hotelId,
        Long buildingId,
        Long floorId,
        String roomNo,
        RoomStatus oldStatus,
        RoomStatus newStatus
) {
}
