package org.azurtian.hms.hotel.service;

import org.azurtian.hms.framework.security.CurrentUser;
import org.azurtian.hms.framework.security.CurrentUserContext;
import org.azurtian.hms.hotel.domain.Floor;
import org.azurtian.hms.hotel.domain.Room;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotelScopeService {
    public boolean canAccess(Room room) {
        return canAccess(room.getHotelId(), room.getBuildingId(), room.getFloorId());
    }

    public boolean canAccess(Long hotelId, Long buildingId, Long floorId) {
        CurrentUser user = CurrentUserContext.required();
        return user.canAccess(hotelId, buildingId, floorId);
    }

    public List<Room> filterRooms(List<Room> rooms) {
        CurrentUser user = CurrentUserContext.required();
        return rooms.stream()
                .filter(room -> user.canAccess(room.getHotelId(), room.getBuildingId(), room.getFloorId()))
                .toList();
    }

    public List<Floor> filterFloors(List<Floor> floors) {
        CurrentUser user = CurrentUserContext.required();
        return floors.stream()
                .filter(floor -> user.canAccess(floor.getHotelId(), floor.getBuildingId(), floor.getId()))
                .toList();
    }
}
