package org.azurtian.hms.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Permission-bearing menu or button entry used for navigation and authorization.
 */
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    private Long parentId;
    private String title;
    private String path;
    private String permission;
    private String type;
    private int sortOrder;

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
