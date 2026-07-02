package org.azurtian.hms.server;

import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.hotel.domain.Building;
import org.azurtian.hms.hotel.domain.Floor;
import org.azurtian.hms.hotel.domain.Hotel;
import org.azurtian.hms.hotel.domain.Room;
import org.azurtian.hms.hotel.domain.RoomType;
import org.azurtian.hms.hotel.repo.BuildingRepository;
import org.azurtian.hms.hotel.repo.FloorRepository;
import org.azurtian.hms.hotel.repo.HotelRepository;
import org.azurtian.hms.hotel.repo.RoomRepository;
import org.azurtian.hms.hotel.repo.RoomTypeRepository;
import org.azurtian.hms.system.domain.SysDataScope;
import org.azurtian.hms.system.domain.SysMenu;
import org.azurtian.hms.system.domain.SysRole;
import org.azurtian.hms.system.domain.SysRoleMenu;
import org.azurtian.hms.system.domain.SysUser;
import org.azurtian.hms.system.domain.SysUserRole;
import org.azurtian.hms.system.repo.SysDataScopeRepository;
import org.azurtian.hms.system.repo.SysMenuRepository;
import org.azurtian.hms.system.repo.SysRoleMenuRepository;
import org.azurtian.hms.system.repo.SysRoleRepository;
import org.azurtian.hms.system.repo.SysUserRepository;
import org.azurtian.hms.system.repo.SysUserRoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class StartupDataSeeder implements CommandLineRunner {
    private final SysUserRepository users;
    private final SysRoleRepository roles;
    private final SysMenuRepository menus;
    private final SysUserRoleRepository userRoles;
    private final SysRoleMenuRepository roleMenus;
    private final SysDataScopeRepository dataScopes;
    private final HotelRepository hotels;
    private final BuildingRepository buildings;
    private final FloorRepository floors;
    private final RoomTypeRepository roomTypes;
    private final RoomRepository rooms;
    private final PasswordEncoder passwordEncoder;

    public StartupDataSeeder(SysUserRepository users, SysRoleRepository roles, SysMenuRepository menus,
                             SysUserRoleRepository userRoles, SysRoleMenuRepository roleMenus, SysDataScopeRepository dataScopes,
                             HotelRepository hotels, BuildingRepository buildings, FloorRepository floors,
                             RoomTypeRepository roomTypes, RoomRepository rooms, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.menus = menus;
        this.userRoles = userRoles;
        this.roleMenus = roleMenus;
        this.dataScopes = dataScopes;
        this.hotels = hotels;
        this.buildings = buildings;
        this.floors = floors;
        this.roomTypes = roomTypes;
        this.rooms = rooms;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        Map<String, SysMenu> menuMap = seedMenus();
        SysRole adminRole = role("admin", "Administrator");
        SysRole managerRole = role("manager", "Manager");
        SysRole staffRole = role("staff", "Staff");
        menus.findAll().forEach(menu -> linkRoleMenu(adminRole, menu));
        List<String> managerPermissions = List.of("system:user:list", "system:user:create", "system:user:update", "system:user:reset",
                "system:role:list", "system:role:update", "system:menu:update", "system:dept:list", "system:dept:update",
                "system:scope:list", "system:scope:update", "system:audit:list", "hotel:room:list", "hotel:room:update",
                "hotel:room:update-status", "hotel:room:checkin", "hotel:room:checkout", "hotel:checkin:list",
                "hotel:operation:list", "hotel:room:import", "hotel:room:export", "system:user:import", "system:user:export");
        List<String> staffPermissions = List.of("hotel:room:list", "hotel:room:update-status", "hotel:room:checkin",
                "hotel:room:checkout", "hotel:checkin:list", "hotel:operation:list");
        managerPermissions.forEach(permission -> linkRoleMenu(managerRole, menuMap.get(permission)));
        staffPermissions.forEach(permission -> linkRoleMenu(staffRole, menuMap.get(permission)));

        SysUser admin = user("admin", "Admin@123", "System Admin", true);
        admin.setAdmin(true);
        users.save(admin);
        SysUser manager = users.save(user("manager", "Manager@123", "Hotel Manager", true));
        SysUser staff = users.save(user("staff", "Staff@123", "Floor Staff", true));
        linkUserRole(admin, adminRole);
        linkUserRole(manager, managerRole);
        linkUserRole(staff, staffRole);

        Hotel hotel = new Hotel();
        hotel.setName("Demo Hotel");
        hotel.setAddress("88 Lake Road");
        hotels.save(hotel);
        Building building = new Building();
        building.setHotelId(hotel.getId());
        building.setName("Building 1");
        buildings.save(building);
        Floor floor = new Floor();
        floor.setHotelId(hotel.getId());
        floor.setBuildingId(building.getId());
        floor.setName("Floor 8");
        floor.setFloorNo(8);
        floors.save(floor);
        RoomType roomType = new RoomType();
        roomType.setHotelId(hotel.getId());
        roomType.setName("Standard King");
        roomType.setCapacity(2);
        roomTypes.save(roomType);
        for (int i = 1; i <= 8; i++) {
            Room room = new Room();
            room.setHotelId(hotel.getId());
            room.setBuildingId(building.getId());
            room.setFloorId(floor.getId());
            room.setRoomTypeId(roomType.getId());
            room.setRoomNo("08%02d".formatted(i));
            room.setStatus(i % 3 == 0 ? RoomStatus.VACANT_DIRTY : RoomStatus.VACANT_CLEAN);
            rooms.save(room);
        }
        scope(manager.getId(), null, hotel.getId(), null, null);
        scope(staff.getId(), null, hotel.getId(), building.getId(), floor.getId());
    }

    private Map<String, SysMenu> seedMenus() {
        List<String> permissions = List.of(
                "system:user:list", "system:user:create", "system:user:update", "system:user:reset", "system:user:import", "system:user:export",
                "system:role:list", "system:role:update", "system:menu:update", "system:dept:list", "system:dept:update",
                "system:scope:list", "system:scope:update", "system:audit:list",
                "hotel:room:list", "hotel:room:update", "hotel:room:update-status", "hotel:room:maintenance-override",
                "hotel:room:checkin", "hotel:room:checkout", "hotel:checkin:list", "hotel:operation:list",
                "hotel:room:import", "hotel:room:export"
        );
        permissions.forEach(permission -> {
            SysMenu menu = new SysMenu();
            menu.setTitle(permission);
            menu.setPermission(permission);
            menu.setPath("/" + permission.replace(':', '/'));
            menu.setType("BUTTON");
            menus.save(menu);
        });
        return menus.findAll().stream().collect(java.util.stream.Collectors.toMap(SysMenu::getPermission, menu -> menu));
    }

    private SysRole role(String code, String name) {
        SysRole role = new SysRole();
        role.setCode(code);
        role.setName(name);
        return roles.save(role);
    }

    private SysUser user(String username, String password, String displayName, boolean enabled) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setEnabled(enabled);
        return user;
    }

    private void linkUserRole(SysUser user, SysRole role) {
        SysUserRole link = new SysUserRole();
        link.setUserId(user.getId());
        link.setRoleId(role.getId());
        userRoles.save(link);
    }

    private void linkRoleMenu(SysRole role, SysMenu menu) {
        if (menu == null) {
            return;
        }
        SysRoleMenu link = new SysRoleMenu();
        link.setRoleId(role.getId());
        link.setMenuId(menu.getId());
        roleMenus.save(link);
    }

    private void scope(Long userId, Long roleId, Long hotelId, Long buildingId, Long floorId) {
        SysDataScope scope = new SysDataScope();
        scope.setUserId(userId);
        scope.setRoleId(roleId);
        scope.setHotelId(hotelId);
        scope.setBuildingId(buildingId);
        scope.setFloorId(floorId);
        dataScopes.save(scope);
    }
}
