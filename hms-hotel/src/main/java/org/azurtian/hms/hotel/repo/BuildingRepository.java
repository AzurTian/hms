package org.azurtian.hms.hotel.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.hotel.domain.Building;

import java.util.List;

public interface BuildingRepository extends HmsMapper<Building> {
    default List<Building> findByHotelId(Long hotelId) {
        return selectList(Wrappers.<Building>lambdaQuery().eq(Building::getHotelId, hotelId));
    }
}
