package org.azurtian.hms.hotel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Floor metadata used for room scoping and staff operations.
 */
@TableName("hotel_floor")
public class Floor extends BaseEntity {
    private Long hotelId;
    private Long buildingId;
    private String name;
    private int floorNo;
    private int sortOrder;

    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getFloorNo() { return floorNo; }
    public void setFloorNo(int floorNo) { this.floorNo = floorNo; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
