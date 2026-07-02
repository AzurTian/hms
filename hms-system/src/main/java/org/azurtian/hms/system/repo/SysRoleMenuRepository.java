package org.azurtian.hms.system.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.system.domain.SysRoleMenu;

import java.util.Collection;
import java.util.List;

public interface SysRoleMenuRepository extends HmsMapper<SysRoleMenu> {
    default List<SysRoleMenu> findByRoleIdIn(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return List.of();
        }
        return selectList(Wrappers.<SysRoleMenu>lambdaQuery().in(SysRoleMenu::getRoleId, roleIds));
    }

    default void deleteByRoleId(Long roleId) {
        delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
    }
}
