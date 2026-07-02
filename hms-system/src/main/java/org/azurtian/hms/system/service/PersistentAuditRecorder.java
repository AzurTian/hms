package org.azurtian.hms.system.service;

import org.azurtian.hms.common.enums.OperationType;
import org.azurtian.hms.framework.audit.AuditRecorder;
import org.azurtian.hms.framework.security.CurrentUser;
import org.azurtian.hms.framework.security.CurrentUserContext;
import org.azurtian.hms.system.domain.AuditLog;
import org.azurtian.hms.system.repo.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class PersistentAuditRecorder implements AuditRecorder {
    private final AuditLogRepository auditLogs;

    public PersistentAuditRecorder(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    @Override
    public void record(OperationType type, String target, String detail, boolean success) {
        AuditLog log = new AuditLog();
        log.setType(type);
        try {
            CurrentUser user = CurrentUserContext.required();
            log.setActorId(user.id());
            log.setActorUsername(user.username());
        } catch (RuntimeException ignored) {
            log.setActorUsername("anonymous");
        }
        log.setTarget(target);
        log.setDetail(detail);
        log.setSuccess(success);
        auditLogs.save(log);
    }
}
