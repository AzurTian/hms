package org.azurtian.hms.hotel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.common.enums.CheckInStatus;
import org.azurtian.hms.framework.persistence.BaseEntity;

import java.time.Instant;

/**
 * Simplified check-in record tied to a room lifecycle.
 */
@TableName("hotel_check_in")
public class CheckInRecord extends BaseEntity {
    private Long roomId;
    private Long hotelId;
    private Long buildingId;
    private Long floorId;
    private String guestName;
    private String phone;
    private String certificateNo;
    private Instant checkInTime;
    private Instant expectedCheckoutTime;
    private Instant actualCheckoutTime;
    private CheckInStatus status = CheckInStatus.ACTIVE;
    private String remark;

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Long getHotelId() { return hotelId; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long buildingId) { this.buildingId = buildingId; }
    public Long getFloorId() { return floorId; }
    public void setFloorId(Long floorId) { this.floorId = floorId; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCertificateNo() { return certificateNo; }
    public void setCertificateNo(String certificateNo) { this.certificateNo = certificateNo; }
    public Instant getCheckInTime() { return checkInTime; }
    public void setCheckInTime(Instant checkInTime) { this.checkInTime = checkInTime; }
    public Instant getExpectedCheckoutTime() { return expectedCheckoutTime; }
    public void setExpectedCheckoutTime(Instant expectedCheckoutTime) { this.expectedCheckoutTime = expectedCheckoutTime; }
    public Instant getActualCheckoutTime() { return actualCheckoutTime; }
    public void setActualCheckoutTime(Instant actualCheckoutTime) { this.actualCheckoutTime = actualCheckoutTime; }
    public CheckInStatus getStatus() { return status; }
    public void setStatus(CheckInStatus status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
