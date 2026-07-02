package org.azurtian.hms.hotel.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.common.enums.CheckInStatus;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.hotel.domain.CheckInRecord;

import java.util.List;
import java.util.Optional;

public interface CheckInRecordRepository extends HmsMapper<CheckInRecord> {
    default Optional<CheckInRecord> findByRoomIdAndStatus(Long roomId, CheckInStatus status) {
        return Optional.ofNullable(selectOne(Wrappers.<CheckInRecord>lambdaQuery()
                .eq(CheckInRecord::getRoomId, roomId)
                .eq(CheckInRecord::getStatus, status)
                .last("limit 1")));
    }

    default List<CheckInRecord> findByFloorId(Long floorId) {
        return selectList(Wrappers.<CheckInRecord>lambdaQuery().eq(CheckInRecord::getFloorId, floorId));
    }
}
