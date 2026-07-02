package org.azurtian.hms.system.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.system.domain.SysUser;

import java.util.Optional;

public interface SysUserRepository extends HmsMapper<SysUser> {
    default Optional<SysUser> findByUsername(String username) {
        return Optional.ofNullable(selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username)
                .last("limit 1")));
    }

    default boolean existsByUsername(String username) {
        Long count = selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        return count != null && count > 0;
    }
}
