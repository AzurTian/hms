package org.azurtian.hms.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Department hierarchy for staff organization.
 */
@TableName("sys_department")
public class SysDepartment extends BaseEntity {
    private Long parentId;
    private String name;
    private int sortOrder;

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
