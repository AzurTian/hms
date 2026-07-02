package org.azurtian.hms.hotel.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.hotel.domain.RoomOperationLog;

import java.util.List;

public interface RoomOperationLogRepository extends HmsMapper<RoomOperationLog> {
    default List<RoomOperationLog> findTop20ByRoomIdOrderByCreatedAtDesc(Long roomId) {
        return selectList(Wrappers.<RoomOperationLog>lambdaQuery()
                .eq(RoomOperationLog::getRoomId, roomId)
                .orderByDesc(RoomOperationLog::getCreatedAt)
                .last("limit 20"));
    }

    default List<RoomOperationLog> findByFloorId(Long floorId) {
        return selectList(Wrappers.<RoomOperationLog>lambdaQuery()
                .eq(RoomOperationLog::getFloorId, floorId)
                .orderByDesc(RoomOperationLog::getCreatedAt));
    }
}
