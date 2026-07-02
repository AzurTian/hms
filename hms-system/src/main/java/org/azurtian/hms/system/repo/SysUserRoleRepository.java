package org.azurtian.hms.system.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.system.domain.SysUserRole;

import java.util.List;

public interface SysUserRoleRepository extends HmsMapper<SysUserRole> {
    default List<SysUserRole> findByUserId(Long userId) {
        return selectList(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
    }

    default void deleteByUserId(Long userId) {
        delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
    }
}
