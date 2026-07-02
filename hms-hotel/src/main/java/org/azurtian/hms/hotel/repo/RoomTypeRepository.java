package org.azurtian.hms.hotel.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.hotel.domain.RoomType;

import java.util.List;

public interface RoomTypeRepository extends HmsMapper<RoomType> {
    default List<RoomType> findByHotelId(Long hotelId) {
        return selectList(Wrappers.<RoomType>lambdaQuery().eq(RoomType::getHotelId, hotelId));
    }
}
