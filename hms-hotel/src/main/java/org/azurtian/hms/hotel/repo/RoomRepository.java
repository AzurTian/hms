package org.azurtian.hms.hotel.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.hotel.domain.Room;

import java.util.List;

public interface RoomRepository extends HmsMapper<Room> {
    default List<Room> findByFloorId(Long floorId) {
        return selectList(Wrappers.<Room>lambdaQuery().eq(Room::getFloorId, floorId).orderByAsc(Room::getRoomNo));
    }

    default boolean existsByFloorIdAndRoomNo(Long floorId, String roomNo) {
        Long count = selectCount(Wrappers.<Room>lambdaQuery()
                .eq(Room::getFloorId, floorId)
                .eq(Room::getRoomNo, roomNo));
        return count != null && count > 0;
    }
}
