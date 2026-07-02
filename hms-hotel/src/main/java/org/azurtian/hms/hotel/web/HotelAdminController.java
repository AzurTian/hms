package org.azurtian.hms.hotel.web;

import org.azurtian.hms.common.api.ApiResponse;
import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.framework.security.PermissionGuard;
import org.azurtian.hms.hotel.domain.Building;
import org.azurtian.hms.hotel.domain.CheckInRecord;
import org.azurtian.hms.hotel.domain.Floor;
import org.azurtian.hms.hotel.domain.Hotel;
import org.azurtian.hms.hotel.domain.Room;
import org.azurtian.hms.hotel.domain.RoomType;
import org.azurtian.hms.hotel.repo.BuildingRepository;
import org.azurtian.hms.hotel.repo.CheckInRecordRepository;
import org.azurtian.hms.hotel.repo.FloorRepository;
import org.azurtian.hms.hotel.repo.HotelRepository;
import org.azurtian.hms.hotel.repo.RoomOperationLogRepository;
import org.azurtian.hms.hotel.repo.RoomTypeRepository;
import org.azurtian.hms.hotel.service.HotelScopeService;
import org.azurtian.hms.hotel.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative hotel-domain APIs for rooms, hierarchy data, and check-in workflows.
 */
@RestController
@RequestMapping("/api/hotel")
@Tag(name = "Hotel Administration", description = "Hotels, buildings, floors, room types, rooms, check-ins, and room history APIs")
public class HotelAdminController {
    private final PermissionGuard permissionGuard;
    private final HotelRepository hotels;
    private final BuildingRepository buildings;
    private final FloorRepository floors;
    private final RoomTypeRepository roomTypes;
    private final CheckInRecordRepository checkIns;
    private final RoomOperationLogRepository operationLogs;
    private final HotelScopeService scopeService;
    private final RoomService roomService;

    public HotelAdminController(PermissionGuard permissionGuard, HotelRepository hotels, BuildingRepository buildings,
                                FloorRepository floors, RoomTypeRepository roomTypes, CheckInRecordRepository checkIns,
                                RoomOperationLogRepository operationLogs, HotelScopeService scopeService, RoomService roomService) {
        this.permissionGuard = permissionGuard;
        this.hotels = hotels;
        this.buildings = buildings;
        this.floors = floors;
        this.roomTypes = roomTypes;
        this.checkIns = checkIns;
        this.operationLogs = operationLogs;
        this.scopeService = scopeService;
        this.roomService = roomService;
    }

    @GetMapping("/hotels")
    @Operation(summary = "List hotels", description = "Returns the available hotel records.")
    public ApiResponse<?> hotels() {
        permissionGuard.require("hotel:room:list");
        return ApiResponse.ok(hotels.findAll());
    }

    @PostMapping("/hotels")
    @Operation(summary = "Create or update hotel", description = "Persists hotel master data.")
    public ApiResponse<?> saveHotel(@RequestBody Hotel hotel) {
        permissionGuard.require("hotel:room:update");
        return ApiResponse.ok(hotels.save(hotel));
    }

    @GetMapping("/buildings")
    @Operation(summary = "List buildings", description = "Returns buildings, optionally filtered by hotel.")
    public ApiResponse<?> buildings(@RequestParam(required = false) Long hotelId) {
        permissionGuard.require("hotel:room:list");
        return ApiResponse.ok(hotelId == null ? buildings.findAll() : buildings.findByHotelId(hotelId));
    }

    @PostMapping("/buildings")
    @Operation(summary = "Create or update building", description = "Persists building metadata.")
    public ApiResponse<?> saveBuilding(@RequestBody Building building) {
        permissionGuard.require("hotel:room:update");
        return ApiResponse.ok(buildings.save(building));
    }

    @GetMapping("/floors")
    @Operation(summary = "List floors", description = "Returns floors visible to the caller, optionally filtered by building.")
    public ApiResponse<?> floors(@RequestParam(required = false) Long buildingId) {
        permissionGuard.require("hotel:room:list");
        return ApiResponse.ok(scopeService.filterFloors(buildingId == null ? floors.findAll() : floors.findByBuildingId(buildingId)));
    }

    @PostMapping("/floors")
    @Operation(summary = "Create or update floor", description = "Persists floor metadata.")
    public ApiResponse<?> saveFloor(@RequestBody Floor floor) {
        permissionGuard.require("hotel:room:update");
        return ApiResponse.ok(floors.save(floor));
    }

    @GetMapping("/room-types")
    @Operation(summary = "List room types", description = "Returns room types, optionally filtered by hotel.")
    public ApiResponse<?> roomTypes(@RequestParam(required = false) Long hotelId) {
        permissionGuard.require("hotel:room:list");
        return ApiResponse.ok(hotelId == null ? roomTypes.findAll() : roomTypes.findByHotelId(hotelId));
    }

    @PostMapping("/room-types")
    @Operation(summary = "Create or update room type", description = "Persists room-type definitions.")
    public ApiResponse<?> saveRoomType(@RequestBody RoomType roomType) {
        permissionGuard.require("hotel:room:update");
        return ApiResponse.ok(roomTypes.save(roomType));
    }

    @GetMapping("/rooms")
    @Operation(summary = "List rooms by floor", description = "Returns scoped rooms for the selected floor.")
    public ApiResponse<?> rooms(@RequestParam Long floorId) {
        return ApiResponse.ok(roomService.listByFloor(floorId));
    }

    @GetMapping("/rooms/{id}")
    @Operation(summary = "Get room detail", description = "Returns one scoped room by id.")
    public ApiResponse<?> room(@PathVariable Long id) {
        return ApiResponse.ok(roomService.getScopedRoom(id));
    }

    @PostMapping("/rooms")
    @Operation(summary = "Create or update room", description = "Persists room metadata after duplicate checks.")
    public ApiResponse<?> saveRoom(@RequestBody Room room) {
        return ApiResponse.ok(roomService.save(room));
    }

    @PutMapping("/rooms/{id}/status")
    @Operation(summary = "Update room status", description = "Applies a status transition and emits room-status events.")
    public ApiResponse<?> updateStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return ApiResponse.ok(roomService.updateStatus(id, request.status(), request.sourceClient(), request.remark()));
    }

    @PostMapping("/rooms/{id}/check-in")
    @Operation(summary = "Check in guest", description = "Creates a simplified check-in record for a vacant clean room.")
    public ApiResponse<?> checkIn(@PathVariable Long id, @RequestBody CheckInRecord request) {
        return ApiResponse.ok(roomService.checkIn(id, request));
    }

    @PostMapping("/check-ins/{id}/checkout")
    @Operation(summary = "Checkout guest", description = "Closes the selected check-in record and moves the room to vacant dirty.")
    public ApiResponse<?> checkout(@PathVariable Long id) {
        return ApiResponse.ok(roomService.checkout(id));
    }

    @GetMapping("/check-ins")
    @Operation(summary = "List check-ins", description = "Returns check-in records, optionally filtered by floor.")
    public ApiResponse<?> checkIns(@RequestParam(required = false) Long floorId) {
        permissionGuard.require("hotel:checkin:list");
        return ApiResponse.ok(floorId == null ? checkIns.findAll() : checkIns.findByFloorId(floorId));
    }

    @GetMapping("/rooms/{id}/history")
    @Operation(summary = "Get room history", description = "Returns recent room-operation history for one scoped room.")
    public ApiResponse<?> history(@PathVariable Long id) {
        return ApiResponse.ok(roomService.history(id));
    }

    @GetMapping("/operation-logs")
    @Operation(summary = "List room operation logs", description = "Returns room operation logs, optionally filtered by floor.")
    public ApiResponse<?> operationLogs(@RequestParam(required = false) Long floorId) {
        permissionGuard.require("hotel:operation:list");
        return ApiResponse.ok(floorId == null ? operationLogs.findAll() : operationLogs.findByFloorId(floorId));
    }

    @Schema(name = "RoomStatusRequest", description = "Payload used to update a room's lifecycle status.")
    public record StatusRequest(
            @Schema(description = "Target room status.", example = "CLEANING")
            RoomStatus status,
            @Schema(description = "Source client label written to the operation log.", example = "staff")
            String sourceClient,
            @Schema(description = "Optional operator remark shown in room history.")
            String remark
    ) {
    }
}
