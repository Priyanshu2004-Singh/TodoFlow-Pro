package com.enterprise.todoapp.service;

import com.enterprise.todoapp.dao.ActivityDAO;
import com.enterprise.todoapp.dao.TodoDAO;
import com.enterprise.todoapp.dto.DashboardStats;
import com.enterprise.todoapp.model.ActivityLog;
import com.enterprise.todoapp.model.Todo;

import java.sql.SQLException;
import java.util.List;

/**
 * Dashboard calculations for a signed-in user.
 */
public class DashboardService {

    private final TodoDAO todoDAO = new TodoDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    public DashboardStats getDashboardStats(int userId) throws SQLException {
        long totalTasks = todoDAO.countByUser(userId);
        long completedTasks = todoDAO.countCompletedByUser(userId);
        long pendingTasks = todoDAO.countPendingByUser(userId);
        long overdueTasks = todoDAO.countOverdueByUser(userId);
        double completionPercentage = totalTasks == 0 ? 0.0 : (completedTasks * 100.0) / totalTasks;
        List<Todo> recentTodos = todoDAO.findRecentByUser(userId, 5);
        List<ActivityLog> recentActivities = activityDAO.findRecentByUser(userId, 6);
        return new DashboardStats(totalTasks, completedTasks, pendingTasks, overdueTasks, completionPercentage, recentTodos, recentActivities);
    }
}
