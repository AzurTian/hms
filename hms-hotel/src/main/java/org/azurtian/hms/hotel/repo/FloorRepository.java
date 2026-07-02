package org.azurtian.hms.hotel.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.hotel.domain.Floor;

import java.util.List;

public interface FloorRepository extends HmsMapper<Floor> {
    default List<Floor> findByBuildingId(Long buildingId) {
        return selectList(Wrappers.<Floor>lambdaQuery().eq(Floor::getBuildingId, buildingId));
    }
}
