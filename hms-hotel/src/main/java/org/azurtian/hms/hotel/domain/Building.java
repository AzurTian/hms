package org.azurtian.hms.hotel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Building metadata nested under a hotel.
 */
@TableName("hotel_building")
public class Building extends BaseEntity {
    private Long hotelId;
    private String name;
    private int sortOrder;

    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
