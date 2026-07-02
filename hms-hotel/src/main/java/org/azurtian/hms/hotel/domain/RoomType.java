package org.azurtian.hms.hotel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Room type definitions shared by rooms inside one hotel.
 */
@TableName("hotel_room_type")
public class RoomType extends BaseEntity {
    private Long hotelId;
    private String name;
    private int capacity;
    private String remark;

    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
