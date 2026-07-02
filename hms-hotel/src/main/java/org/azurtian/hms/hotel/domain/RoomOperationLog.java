package org.azurtian.hms.hotel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.common.enums.OperationType;
import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Chronological room operation history used for audit and room detail views.
 */
@TableName("hotel_room_operation")
public class RoomOperationLog extends BaseEntity {
    private Long roomId;
    private Long hotelId;
    private Long buildingId;
    private Long floorId;
    private OperationType operationType;
    private RoomStatus oldStatus;
    private RoomStatus newStatus;
    private Long actorId;
    private String actorUsername;
    private String sourceClient;
    private String remark;

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }
    public Long getFloorId() { return floorId; }
    public void setFloorId(Long floorId) { this.floorId = floorId; }
    public OperationType getOperationType() { return operationType; }
    public void setOperationType(OperationType operationType) { this.operationType = operationType; }
    public RoomStatus getOldStatus() { return oldStatus; }
    public void setOldStatus(RoomStatus oldStatus) { this.oldStatus = oldStatus; }
    public RoomStatus getNewStatus() { return newStatus; }
    public void setNewStatus(RoomStatus newStatus) { this.newStatus = newStatus; }
    public Long getActorId() { return actorId; }
    public void setActorId(Long actorId) { this.actorId = actorId; }
    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }
    public String getSourceClient() { return sourceClient; }
    public void setSourceClient(String sourceClient) { this.sourceClient = sourceClient; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
