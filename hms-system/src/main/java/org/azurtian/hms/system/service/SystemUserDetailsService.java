package org.azurtian.hms.system.service;

import org.azurtian.hms.framework.security.CurrentUser;
import org.azurtian.hms.framework.security.DataScopeGrant;
import org.azurtian.hms.framework.security.HmsUserDetails;
import org.azurtian.hms.system.domain.SysDataScope;
import org.azurtian.hms.system.domain.SysMenu;
import org.azurtian.hms.system.domain.SysRole;
import org.azurtian.hms.system.domain.SysUser;
import org.azurtian.hms.system.repo.SysDataScopeRepository;
import org.azurtian.hms.system.repo.SysMenuRepository;
import org.azurtian.hms.system.repo.SysRoleMenuRepository;
import org.azurtian.hms.system.repo.SysRoleRepository;
import org.azurtian.hms.system.repo.SysUserRepository;
import org.azurtian.hms.system.repo.SysUserRoleRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SystemUserDetailsService implements UserDetailsService {
    private final SysUserRepository users;
    private final SysUserRoleRepository userRoles;
    private final SysRoleRepository roles;
    private final SysRoleMenuRepository roleMenus;
    private final SysMenuRepository menus;
    private final SysDataScopeRepository dataScopes;

    public SystemUserDetailsService(
            SysUserRepository users,
            SysUserRoleRepository userRoles,
            SysRoleRepository roles,
            SysRoleMenuRepository roleMenus,
            SysMenuRepository menus,
            SysDataScopeRepository dataScopes
    ) {
        this.users = users;
        this.userRoles = userRoles;
        this.roles = roles;
        this.roleMenus = roleMenus;
        this.menus = menus;
        this.dataScopes = dataScopes;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrId) throws UsernameNotFoundException {
        SysUser user = findUser(usernameOrId);
        List<Long> roleIds = userRoles.findByUserId(user.getId()).stream().map(ur -> ur.getRoleId()).toList();
        List<SysRole> enabledRoles = roles.findAllById(roleIds).stream().filter(SysRole::isEnabled).toList();
        Set<String> permissions = permissions(enabledRoles.stream().map(SysRole::getId).toList(), user.isAdmin());
        Set<DataScopeGrant> grants = scopes(user.getId(), enabledRoles.stream().map(SysRole::getId).toList());
        CurrentUser currentUser = new CurrentUser(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.isAdmin(),
                permissions,
                grants
        );
        return new HmsUserDetails(currentUser, user.getPassword(), user.isEnabled());
    }

    private SysUser findUser(String usernameOrId) {
        try {
            Long id = Long.valueOf(usernameOrId);
            return users.findById(id).orElseThrow(() -> new UsernameNotFoundException(usernameOrId));
        } catch (NumberFormatException ignored) {
            return users.findByUsername(usernameOrId).orElseThrow(() -> new UsernameNotFoundException(usernameOrId));
        }
    }

    private Set<String> permissions(Collection<Long> roleIds, boolean admin) {
        if (admin) {
            Set<String> all = new HashSet<>();
            menus.findAll().stream().map(SysMenu::getPermission).filter(p -> p != null && !p.isBlank()).forEach(all::add);
            return all;
        }
        Set<Long> menuIds = new HashSet<>();
        roleMenus.findByRoleIdIn(roleIds).forEach(rm -> menuIds.add(rm.getMenuId()));
        Set<String> result = new HashSet<>();
        menus.findAllById(menuIds).stream().map(SysMenu::getPermission).filter(p -> p != null && !p.isBlank()).forEach(result::add);
        return result;
    }

    private Set<DataScopeGrant> scopes(Long userId, Collection<Long> roleIds) {
        Set<DataScopeGrant> result = new HashSet<>();
        dataScopes.findByUserIdOrRoleIdIn(userId, roleIds).stream()
                .map(this::toGrant)
                .forEach(result::add);
        return result;
    }

    private DataScopeGrant toGrant(SysDataScope scope) {
        return new DataScopeGrant(scope.getHotelId(), scope.getBuildingId(), scope.getFloorId());
    }
}
