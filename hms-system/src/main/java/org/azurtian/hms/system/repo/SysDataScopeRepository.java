package org.azurtian.hms.system.repo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.system.domain.SysDataScope;

import java.util.Collection;
import java.util.List;

public interface SysDataScopeRepository extends HmsMapper<SysDataScope> {
    default List<SysDataScope> findByUserIdOrRoleIdIn(Long userId, Collection<Long> roleIds) {
        LambdaQueryWrapper<SysDataScope> query = Wrappers.<SysDataScope>lambdaQuery()
                .eq(SysDataScope::getUserId, userId);
        if (roleIds != null && !roleIds.isEmpty()) {
            query.or(wrapper -> wrapper.in(SysDataScope::getRoleId, roleIds));
        }
        return selectList(query);
    }

    default void deleteByUserId(Long userId) {
        delete(Wrappers.<SysDataScope>lambdaQuery().eq(SysDataScope::getUserId, userId));
    }

    default void deleteByRoleId(Long roleId) {
        delete(Wrappers.<SysDataScope>lambdaQuery().eq(SysDataScope::getRoleId, roleId));
    }
}
