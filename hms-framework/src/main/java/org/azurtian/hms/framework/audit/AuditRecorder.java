package org.azurtian.hms.framework.audit;

import org.azurtian.hms.common.enums.OperationType;

public interface AuditRecorder {
    void record(OperationType type, String target, String detail, boolean success);
}
