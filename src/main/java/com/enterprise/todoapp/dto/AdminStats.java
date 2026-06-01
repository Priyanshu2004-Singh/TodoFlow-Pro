package com.enterprise.todoapp.dto;

import com.enterprise.todoapp.model.ActivityLog;
import com.enterprise.todoapp.model.User;

import java.util.Collections;
import java.util.List;

/**
 * System-wide metrics for the admin dashboard.
 */
public class AdminStats {

    private final long totalUsers;
    private final long activeUsers;
    private final long totalTasks;
    private final long completedTasks;
    private final long pendingTasks;
    private final List<User> users;
    private final List<ActivityLog> recentActivities;

    public AdminStats(long totalUsers,
                      long activeUsers,
                      long totalTasks,
                      long completedTasks,
                      long pendingTasks,
                      List<User> users,
                      List<ActivityLog> recentActivities) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.users = users == null ? Collections.emptyList() : Collections.unmodifiableList(users);
        this.recentActivities = recentActivities == null ? Collections.emptyList() : Collections.unmodifiableList(recentActivities);
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<ActivityLog> getRecentActivities() {
        return recentActivities;
    }
}
