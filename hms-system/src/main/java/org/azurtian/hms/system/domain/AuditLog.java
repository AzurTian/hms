package org.azurtian.hms.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.common.enums.OperationType;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Persistent audit event emitted for security-sensitive actions.
 */
@TableName("sys_audit_log")
public class AuditLog extends BaseEntity {
    private OperationType type;
    private Long actorId;
    private String actorUsername;
    private String target;
    private String detail;
    private boolean success;

    public OperationType getType() { return type; }
    public void setType(OperationType type) { this.type = type; }
    public Long getActorId() { return actorId; }
    public void setActorId(Long actorId) { this.actorId = actorId; }
    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}
