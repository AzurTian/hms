package org.azurtian.hms.hotel.service;

import org.azurtian.hms.common.enums.CheckInStatus;
import org.azurtian.hms.common.enums.OperationType;
import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.common.exception.BizException;
import org.azurtian.hms.common.exception.ForbiddenException;
import org.azurtian.hms.framework.security.CurrentUser;
import org.azurtian.hms.framework.security.CurrentUserContext;
import org.azurtian.hms.framework.security.PermissionGuard;
import org.azurtian.hms.hotel.domain.CheckInRecord;
import org.azurtian.hms.hotel.domain.Room;
import org.azurtian.hms.hotel.domain.RoomOperationLog;
import org.azurtian.hms.hotel.repo.CheckInRecordRepository;
import org.azurtian.hms.hotel.repo.RoomOperationLogRepository;
import org.azurtian.hms.hotel.repo.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository rooms;
    private final CheckInRecordRepository checkIns;
    private final RoomOperationLogRepository operationLogs;
    private final HotelScopeService scopeService;
    private final RoomEventPublisher publisher;
    private final PermissionGuard permissionGuard;

    public RoomService(RoomRepository rooms, CheckInRecordRepository checkIns, RoomOperationLogRepository operationLogs,
                       HotelScopeService scopeService, RoomEventPublisher publisher, PermissionGuard permissionGuard) {
        this.rooms = rooms;
        this.checkIns = checkIns;
        this.operationLogs = operationLogs;
        this.scopeService = scopeService;
        this.publisher = publisher;
        this.permissionGuard = permissionGuard;
    }

    public List<Room> listByFloor(Long floorId) {
        permissionGuard.require("hotel:room:list");
        return scopeService.filterRooms(rooms.findByFloorId(floorId));
    }

    public Room getScopedRoom(Long id) {
        Room room = rooms.findById(id).orElseThrow(() -> new BizException(404, "Room not found"));
        if (!scopeService.canAccess(room)) {
            throw new ForbiddenException("Room is outside current data scope");
        }
        return room;
    }

    public Room save(Room room) {
        permissionGuard.require("hotel:room:update");
        if (room.getId() == null && rooms.existsByFloorIdAndRoomNo(room.getFloorId(), room.getRoomNo())) {
            throw new BizException("Duplicate room number on the same floor");
        }
        return rooms.save(room);
    }

    @Transactional
    public Room updateStatus(Long roomId, RoomStatus nextStatus, String sourceClient, String remark) {
        permissionGuard.require("hotel:room:update-status");
        Room room = getScopedRoom(roomId);
        RoomStatus old = room.getStatus();
        boolean override = CurrentUserContext.required().hasPermission("hotel:room:maintenance-override");
        if (!old.canTransitionTo(nextStatus, override)) {
            throw new BizException("Invalid room status transition: " + old + " -> " + nextStatus);
        }
        room.setStatus(nextStatus);
        Room saved = rooms.save(room);
        appendLog(saved, OperationType.ROOM_STATUS, old, nextStatus, sourceClient, remark);
        publisher.publish(new RoomStatusEvent(saved.getId(), saved.getHotelId(), saved.getBuildingId(), saved.getFloorId(), saved.getRoomNo(), old, nextStatus));
        return saved;
    }

    @Transactional
    public CheckInRecord checkIn(Long roomId, CheckInRecord request) {
        permissionGuard.require("hotel:room:checkin");
        Room room = getScopedRoom(roomId);
        if (room.getStatus() != RoomStatus.VACANT_CLEAN) {
            throw new BizException("Only VACANT_CLEAN rooms can be checked in");
        }
        checkIns.findByRoomIdAndStatus(roomId, CheckInStatus.ACTIVE).ifPresent(active -> {
            throw new BizException("Room already has an active check-in");
        });
        request.setRoomId(room.getId());
        request.setHotelId(room.getHotelId());
        request.setBuildingId(room.getBuildingId());
        request.setFloorId(room.getFloorId());
        request.setCheckInTime(request.getCheckInTime() == null ? Instant.now() : request.getCheckInTime());
        request.setStatus(CheckInStatus.ACTIVE);
        CheckInRecord saved = checkIns.save(request);
        RoomStatus old = room.getStatus();
        room.setStatus(RoomStatus.OCCUPIED);
        rooms.save(room);
        appendLog(room, OperationType.CHECK_IN, old, RoomStatus.OCCUPIED, "api", "check-in " + saved.getGuestName());
        publisher.publish(new RoomStatusEvent(room.getId(), room.getHotelId(), room.getBuildingId(), room.getFloorId(), room.getRoomNo(), old, RoomStatus.OCCUPIED));
        return saved;
    }

    @Transactional
    public CheckInRecord checkout(Long checkInId) {
        permissionGuard.require("hotel:room:checkout");
        CheckInRecord record = checkIns.findById(checkInId).orElseThrow(() -> new BizException(404, "Check-in not found"));
        Room room = getScopedRoom(record.getRoomId());
        record.setStatus(CheckInStatus.CHECKED_OUT);
        record.setActualCheckoutTime(Instant.now());
        CheckInRecord saved = checkIns.save(record);
        RoomStatus old = room.getStatus();
        room.setStatus(RoomStatus.VACANT_DIRTY);
        rooms.save(room);
        appendLog(room, OperationType.CHECK_OUT, old, RoomStatus.VACANT_DIRTY, "api", "checkout");
        publisher.publish(new RoomStatusEvent(room.getId(), room.getHotelId(), room.getBuildingId(), room.getFloorId(), room.getRoomNo(), old, RoomStatus.VACANT_DIRTY));
        return saved;
    }

    public List<RoomOperationLog> history(Long roomId) {
        Room room = getScopedRoom(roomId);
        return operationLogs.findTop20ByRoomIdOrderByCreatedAtDesc(room.getId());
    }

    private void appendLog(Room room, OperationType type, RoomStatus oldStatus, RoomStatus newStatus, String sourceClient, String remark) {
        CurrentUser user = CurrentUserContext.required();
        RoomOperationLog log = new RoomOperationLog();
        log.setRoomId(room.getId());
        log.setHotelId(room.getHotelId());
        log.setBuildingId(room.getBuildingId());
        log.setFloorId(room.getFloorId());
        log.setOperationType(type);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setActorId(user.id());
        log.setActorUsername(user.username());
        log.setSourceClient(sourceClient);
        log.setRemark(remark);
        operationLogs.save(log);
    }
}
