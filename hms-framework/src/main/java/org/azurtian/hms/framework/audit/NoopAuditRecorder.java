package org.azurtian.hms.framework.audit;

import org.azurtian.hms.common.enums.OperationType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(AuditRecorder.class)
public class NoopAuditRecorder implements AuditRecorder {
    @Override
    public void record(OperationType type, String target, String detail, boolean success) {
    }
}
