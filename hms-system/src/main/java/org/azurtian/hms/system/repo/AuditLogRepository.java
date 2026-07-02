package org.azurtian.hms.system.repo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.azurtian.hms.framework.persistence.HmsMapper;
import org.azurtian.hms.system.domain.AuditLog;

import java.util.List;

public interface AuditLogRepository extends HmsMapper<AuditLog> {
    default List<AuditLog> findPage(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        return selectList(Wrappers.<AuditLog>lambdaQuery()
                .orderByDesc(AuditLog::getCreatedAt)
                .last("limit " + safeSize + " offset " + (safePage * safeSize)));
    }
}
