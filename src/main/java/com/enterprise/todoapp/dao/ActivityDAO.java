package com.enterprise.todoapp.dao;

import com.enterprise.todoapp.model.ActivityLog;
import com.enterprise.todoapp.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for activity logging.
 */
public class ActivityDAO extends BaseDao {

    public int log(ActivityLog log) throws SQLException {
        String sql = "INSERT INTO activity_logs (user_id, action_type, entity_type, entity_id, details, created_at) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, log.getUserId());
            statement.setString(2, log.getActionType());
            statement.setString(3, log.getEntityType());
            if (log.getEntityId() == null) {
                statement.setObject(4, null);
            } else {
                statement.setInt(4, log.getEntityId());
            }
            statement.setString(5, log.getDetails());
            statement.executeUpdate();
            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<ActivityLog> findRecentByUser(int userId, int limit) throws SQLException {
        String sql = "SELECT TOP (?) * FROM activity_logs WHERE user_id = ? ORDER BY created_at DESC";
        List<ActivityLog> activityLogs = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    activityLogs.add(mapActivity(resultSet));
                }
            }
        }
        return activityLogs;
    }

    public List<ActivityLog> findRecentForAdmin(int limit) throws SQLException {
        String sql = "SELECT TOP (?) * FROM activity_logs ORDER BY created_at DESC";
        List<ActivityLog> activityLogs = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    activityLogs.add(mapActivity(resultSet));
                }
            }
        }
        return activityLogs;
    }

    private ActivityLog mapActivity(ResultSet resultSet) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(resultSet.getInt("id"));
        log.setUserId(resultSet.getInt("user_id"));
        log.setActionType(resultSet.getString("action_type"));
        log.setEntityType(resultSet.getString("entity_type"));
        log.setEntityId(getNullableInt(resultSet, "entity_id"));
        log.setDetails(resultSet.getString("details"));
        log.setCreatedAt(getLocalDateTime(resultSet, "created_at"));
        return log;
    }
}
