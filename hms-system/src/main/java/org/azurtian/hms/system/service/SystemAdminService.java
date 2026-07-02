package org.azurtian.hms.system.service;

import org.azurtian.hms.common.exception.BizException;
import org.azurtian.hms.system.domain.SysRoleMenu;
import org.azurtian.hms.system.domain.SysUser;
import org.azurtian.hms.system.domain.SysUserRole;
import org.azurtian.hms.system.repo.SysRoleMenuRepository;
import org.azurtian.hms.system.repo.SysUserRepository;
import org.azurtian.hms.system.repo.SysUserRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemAdminService {
    private final SysUserRepository users;
    private final SysUserRoleRepository userRoles;
    private final SysRoleMenuRepository roleMenus;
    private final PasswordEncoder passwordEncoder;

    public SystemAdminService(SysUserRepository users, SysUserRoleRepository userRoles, SysRoleMenuRepository roleMenus, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.userRoles = userRoles;
        this.roleMenus = roleMenus;
        this.passwordEncoder = passwordEncoder;
    }

    public SysUser createUser(SysUser user, List<Long> roleIds) {
        if (users.existsByUsername(user.getUsername())) {
            throw new BizException("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        SysUser saved = users.save(user);
        assignRoles(saved.getId(), roleIds);
        return saved;
    }

    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        userRoles.deleteByUserId(userId);
        for (Long roleId : roleIds) {
            SysUserRole relation = new SysUserRole();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            userRoles.save(relation);
        }
    }

    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenus.deleteByRoleId(roleId);
        for (Long menuId : menuIds) {
            SysRoleMenu relation = new SysRoleMenu();
            relation.setRoleId(roleId);
            relation.setMenuId(menuId);
            roleMenus.save(relation);
        }
    }

    public void resetPassword(Long userId, String password) {
        SysUser user = users.findById(userId).orElseThrow(() -> new BizException(404, "User not found"));
        user.setPassword(passwordEncoder.encode(password));
        users.save(user);
    }
}
