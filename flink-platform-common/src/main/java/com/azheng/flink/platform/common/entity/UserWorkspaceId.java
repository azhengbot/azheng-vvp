package com.azheng.flink.platform.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * 用户工作空间复合主键
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserWorkspaceId implements Serializable {
    
    private String userId;
    private String workspaceId;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserWorkspaceId that = (UserWorkspaceId) o;
        return Objects.equals(userId, that.userId) && 
               Objects.equals(workspaceId, that.workspaceId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId, workspaceId);
    }
}