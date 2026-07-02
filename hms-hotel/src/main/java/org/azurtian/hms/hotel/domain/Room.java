package org.azurtian.hms.hotel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Room aggregate root used by both management and staff room operations.
 */
@TableName("hotel_room")
public class Room extends BaseEntity {
    private Long hotelId;
    private Long buildingId;
    private Long floorId;
    private Long roomTypeId;
    private String roomNo;
    private RoomStatus status = RoomStatus.VACANT_CLEAN;
    private String remark;

    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }
    public Long getFloorId() { return floorId; }
    public void setFloorId(Long floorId) { this.floorId = floorId; }
    public Long getRoomTypeId() { return roomTypeId; }
    public void setRoomTypeId(Long roomTypeId) { this.roomTypeId = roomTypeId; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
