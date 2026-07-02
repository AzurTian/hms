package org.azurtian.hms.hotel.web;

import org.azurtian.hms.common.api.ApiResponse;
import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.hotel.domain.Room;
import org.azurtian.hms.hotel.repo.RoomRepository;
import org.azurtian.hms.hotel.service.HotelScopeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dashboard endpoints that aggregate scoped room state for managers.
 */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Scoped dashboard aggregation APIs")
public class DashboardController {
    private final RoomRepository rooms;
    private final HotelScopeService scopeService;

    public DashboardController(RoomRepository rooms, HotelScopeService scopeService) {
        this.rooms = rooms;
        this.scopeService = scopeService;
    }

    @GetMapping("/room-status")
    @Operation(summary = "Get room status counts", description = "Returns room-status totals scoped to the current user's accessible hotels, buildings, and floors.")
    public ApiResponse<?> roomStatus() {
        Map<RoomStatus, Long> counts = scopeService.filterRooms(rooms.findAll()).stream()
                .collect(Collectors.groupingBy(Room::getStatus, Collectors.counting()));
        Arrays.stream(RoomStatus.values()).forEach(status -> counts.putIfAbsent(status, 0L));
        return ApiResponse.ok(counts);
    }
}
