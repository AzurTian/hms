package org.azurtian.hms.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * System account used by the admin console and staff workbench.
 */
@TableName("sys_user")
public class SysUser extends BaseEntity {
    private String username;
    private String password;
    private String displayName;
    private String phone;
    private Long departmentId;
    private boolean enabled = true;
    private boolean admin;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
}
