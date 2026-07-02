package org.azurtian.hms.system.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.system.domain.SysRole;

import java.util.Optional;

public interface SysRoleRepository extends HmsMapper<SysRole> {
    default Optional<SysRole> findByCode(String code) {
        return Optional.ofNullable(selectOne(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getCode, code)
                .last("limit 1")));
    }
}
