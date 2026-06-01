package com.enterprise.todoapp.service;

import com.enterprise.todoapp.dao.ActivityDAO;
import com.enterprise.todoapp.dao.TodoDAO;
import com.enterprise.todoapp.dao.UserDAO;
import com.enterprise.todoapp.dto.AdminStats;
import com.enterprise.todoapp.model.ActivityLog;
import com.enterprise.todoapp.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin-specific operations and analytics.
 */
public class AdminService {

    private final UserDAO userDAO = new UserDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    public boolean deleteUser(int userId) throws SQLException {
        return userDAO.deleteById(userId);
    }

    public AdminStats getAdminStats() throws SQLException {
        List<User> users = userDAO.findAll();
        long totalUsers = users.size();
        long activeUsers = users.stream().filter(User::isActive).count();
        long totalTasks = countAllTodos();
        long completedTasks = countAllTodosByStatus("COMPLETED");
        long pendingTasks = countAllTodosByStatus("PENDING");
        List<ActivityLog> recentActivities = activityDAO.findRecentForAdmin(8);
        return new AdminStats(totalUsers, activeUsers, totalTasks, completedTasks, pendingTasks, users, recentActivities);
    }

    private long countAllTodos() throws SQLException {
        try (Connection connection = com.enterprise.todoapp.util.DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM todos");
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        }
    }

    private long countAllTodosByStatus(String status) throws SQLException {
        try (Connection connection = com.enterprise.todoapp.util.DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM todos WHERE status = ?")) {
            statement.setString(1, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        }
    }
}
