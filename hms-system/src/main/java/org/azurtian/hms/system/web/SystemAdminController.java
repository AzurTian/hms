package org.azurtian.hms.system.web;

import org.azurtian.hms.common.api.ApiResponse;
import org.azurtian.hms.common.enums.OperationType;
import org.azurtian.hms.framework.audit.AuditRecorder;
import org.azurtian.hms.framework.security.CurrentUserContext;
import org.azurtian.hms.framework.security.PermissionGuard;
import org.azurtian.hms.system.domain.SysDataScope;
import org.azurtian.hms.system.domain.SysDepartment;
import org.azurtian.hms.system.domain.SysMenu;
import org.azurtian.hms.system.domain.SysRole;
import org.azurtian.hms.system.domain.SysUser;
import org.azurtian.hms.system.repo.AuditLogRepository;
import org.azurtian.hms.system.repo.SysDataScopeRepository;
import org.azurtian.hms.system.repo.SysDepartmentRepository;
import org.azurtian.hms.system.repo.SysMenuRepository;
import org.azurtian.hms.system.repo.SysRoleRepository;
import org.azurtian.hms.system.repo.SysUserRepository;
import org.azurtian.hms.system.service.SystemAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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

import java.util.List;
import java.util.Map;

/**
 * Administrative APIs for users, roles, menus, scopes, and audit views.
 */
@RestController
@RequestMapping("/api/system")
@Tag(name = "System Administration", description = "Users, roles, menus, departments, data scopes, and audit APIs")
public class SystemAdminController {
    private final PermissionGuard permissionGuard;
    private final SysUserRepository users;
    private final SysRoleRepository roles;
    private final SysMenuRepository menus;
    private final SysDepartmentRepository departments;
    private final SysDataScopeRepository dataScopes;
    private final AuditLogRepository auditLogs;
    private final SystemAdminService adminService;
    private final AuditRecorder auditRecorder;

    public SystemAdminController(PermissionGuard permissionGuard, SysUserRepository users, SysRoleRepository roles,
                                 SysMenuRepository menus, SysDepartmentRepository departments, SysDataScopeRepository dataScopes,
                                 AuditLogRepository auditLogs, SystemAdminService adminService, AuditRecorder auditRecorder) {
        this.permissionGuard = permissionGuard;
        this.users = users;
        this.roles = roles;
        this.menus = menus;
        this.departments = departments;
        this.dataScopes = dataScopes;
        this.auditLogs = auditLogs;
        this.adminService = adminService;
        this.auditRecorder = auditRecorder;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the authenticated user payload resolved from the current JWT.")
    public ApiResponse<?> me() {
        return ApiResponse.ok(CurrentUserContext.required());
    }

    @GetMapping("/users")
    @Operation(summary = "List users", description = "Returns all managed users visible to the caller.")
    public ApiResponse<?> users() {
        permissionGuard.require("system:user:list");
        return ApiResponse.ok(users.findAll());
    }

    @PostMapping("/users")
    @Operation(summary = "Create user", description = "Creates a new user and assigns the selected roles.")
    public ApiResponse<?> createUser(@RequestBody UserCreateRequest request) {
        permissionGuard.require("system:user:create");
        SysUser user = request.user();
        SysUser saved = adminService.createUser(user, request.roleIds());
        auditRecorder.record(OperationType.ACCOUNT, saved.getUsername(), "created account", true);
        return ApiResponse.ok(saved);
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "Update user", description = "Updates mutable user fields while preserving the existing password hash.")
    public ApiResponse<?> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        permissionGuard.require("system:user:update");
        user.setId(id);
        SysUser old = users.findById(id).orElseThrow();
        user.setPassword(old.getPassword());
        users.save(user);
        auditRecorder.record(OperationType.ACCOUNT, user.getUsername(), "updated account", true);
        return ApiResponse.ok(user);
    }

    @PostMapping("/users/{id}/roles")
    @Operation(summary = "Assign user roles", description = "Replaces the selected user's role assignments.")
    public ApiResponse<?> assignRoles(@PathVariable Long id, @RequestBody IdsRequest request) {
        permissionGuard.require("system:user:update");
        adminService.assignRoles(id, request.ids());
        auditRecorder.record(OperationType.PERMISSION, "user:" + id, "assigned roles", true);
        return ApiResponse.ok();
    }

    @PostMapping("/users/{id}/reset-password")
    @Operation(summary = "Reset user password", description = "Replaces the selected user's password with the supplied value or the default reset password.")
    public ApiResponse<?> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        permissionGuard.require("system:user:reset");
        adminService.resetPassword(id, body.getOrDefault("password", "Change@123"));
        auditRecorder.record(OperationType.ACCOUNT, "user:" + id, "reset password", true);
        return ApiResponse.ok();
    }

    @GetMapping("/roles")
    @Operation(summary = "List roles", description = "Returns all system roles.")
    public ApiResponse<?> roles() {
        permissionGuard.require("system:role:list");
        return ApiResponse.ok(roles.findAll());
    }

    @PostMapping("/roles")
    @Operation(summary = "Create or update role", description = "Persists a role definition.")
    public ApiResponse<?> saveRole(@RequestBody SysRole role) {
        permissionGuard.require("system:role:update");
        return ApiResponse.ok(roles.save(role));
    }

    @PostMapping("/roles/{id}/menus")
    @Operation(summary = "Assign role menus", description = "Replaces the selected role's menu and button grants.")
    public ApiResponse<?> assignMenus(@PathVariable Long id, @RequestBody IdsRequest request) {
        permissionGuard.require("system:role:update");
        adminService.assignMenus(id, request.ids());
        auditRecorder.record(OperationType.PERMISSION, "role:" + id, "assigned menus", true);
        return ApiResponse.ok();
    }

    @GetMapping("/menus")
    @Operation(summary = "List menus", description = "Returns all menu and button permission definitions.")
    public ApiResponse<?> menus() {
        return ApiResponse.ok(menus.findAll());
    }

    @PostMapping("/menus")
    @Operation(summary = "Create or update menu", description = "Persists a menu or button permission definition.")
    public ApiResponse<?> saveMenu(@RequestBody SysMenu menu) {
        permissionGuard.require("system:menu:update");
        return ApiResponse.ok(menus.save(menu));
    }

    @GetMapping("/departments")
    @Operation(summary = "List departments", description = "Returns all departments available for staff assignment.")
    public ApiResponse<?> departments() {
        permissionGuard.require("system:dept:list");
        return ApiResponse.ok(departments.findAll());
    }

    @PostMapping("/departments")
    @Operation(summary = "Create or update department", description = "Persists a department node.")
    public ApiResponse<?> saveDepartment(@RequestBody SysDepartment department) {
        permissionGuard.require("system:dept:update");
        return ApiResponse.ok(departments.save(department));
    }

    @GetMapping("/data-scopes")
    @Operation(summary = "List data scopes", description = "Returns all hotel, building, and floor scope grants.")
    public ApiResponse<?> scopes() {
        permissionGuard.require("system:scope:list");
        return ApiResponse.ok(dataScopes.findAll());
    }

    @PostMapping("/data-scopes")
    @Operation(summary = "Create or update data scope", description = "Persists a data-scope grant for a role or user.")
    public ApiResponse<?> saveScope(@RequestBody SysDataScope scope) {
        permissionGuard.require("system:scope:update");
        return ApiResponse.ok(dataScopes.save(scope));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "List audit logs", description = "Returns a descending page of audit log entries.")
    public ApiResponse<?> auditLogs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        permissionGuard.require("system:audit:list");
        return ApiResponse.ok(Map.of(
                "content", auditLogs.findPage(page, size),
                "page", page,
                "size", size,
                "total", auditLogs.count()
        ));
    }

    @Schema(name = "UserCreateRequest", description = "Payload used to create a user and assign its initial roles.")
    public record UserCreateRequest(
            @Schema(description = "User entity payload to persist.")
            SysUser user,
            @ArraySchema(schema = @Schema(description = "Role ids assigned to the new user."))
            List<Long> roleIds
    ) {
    }

    @Schema(name = "IdsRequest", description = "Identifier list wrapper used by bulk assignment endpoints.")
    public record IdsRequest(
            @ArraySchema(schema = @Schema(description = "Referenced entity id."))
            List<Long> ids
    ) {
    }
}
