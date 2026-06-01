package com.enterprise.todoapp.dto;

import com.enterprise.todoapp.model.ActivityLog;
import com.enterprise.todoapp.model.Todo;

import java.util.Collections;
import java.util.List;

/**
 * Dashboard metrics and recent collections.
 */
public class DashboardStats {

    private final long totalTasks;
    private final long completedTasks;
    private final long pendingTasks;
    private final long overdueTasks;
    private final double completionPercentage;
    private final List<Todo> recentTodos;
    private final List<ActivityLog> recentActivities;

    public DashboardStats(long totalTasks,
                          long completedTasks,
                          long pendingTasks,
                          long overdueTasks,
                          double completionPercentage,
                          List<Todo> recentTodos,
                          List<ActivityLog> recentActivities) {
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.overdueTasks = overdueTasks;
        this.completionPercentage = completionPercentage;
        this.recentTodos = recentTodos == null ? Collections.emptyList() : Collections.unmodifiableList(recentTodos);
        this.recentActivities = recentActivities == null ? Collections.emptyList() : Collections.unmodifiableList(recentActivities);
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

    public long getOverdueTasks() {
        return overdueTasks;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public List<Todo> getRecentTodos() {
        return recentTodos;
    }

    public List<ActivityLog> getRecentActivities() {
        return recentActivities;
    }
}
