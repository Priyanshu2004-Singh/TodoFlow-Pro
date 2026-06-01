package com.enterprise.todoapp.dao;

import com.enterprise.todoapp.dto.PageResult;
import com.enterprise.todoapp.dto.TodoFilter;
import com.enterprise.todoapp.model.Todo;
import com.enterprise.todoapp.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for todo entities and statistics.
 */
public class TodoDAO extends BaseDao {

    public int create(Todo todo) throws SQLException {
        String sql = "INSERT INTO todos (user_id, category_id, title, description, priority, status, due_date, completed_at, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, todo.getUserId());
            if (todo.getCategoryId() == null) {
                statement.setObject(2, null);
            } else {
                statement.setInt(2, todo.getCategoryId());
            }
            statement.setString(3, todo.getTitle());
            statement.setString(4, todo.getDescription());
            statement.setString(5, todo.getPriority());
            statement.setString(6, todo.getStatus());
            if (todo.getDueDate() == null) {
                statement.setObject(7, null);
            } else {
                statement.setDate(7, java.sql.Date.valueOf(todo.getDueDate()));
            }
            if (todo.getCompletedAt() == null) {
                statement.setObject(8, null);
            } else {
                statement.setTimestamp(8, Timestamp.valueOf(todo.getCompletedAt()));
            }
            statement.executeUpdate();
            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Todo todo) throws SQLException {
        String sql = "UPDATE todos SET category_id = ?, title = ?, description = ?, priority = ?, status = ?, due_date = ?, completed_at = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (todo.getCategoryId() == null) {
                statement.setObject(1, null);
            } else {
                statement.setInt(1, todo.getCategoryId());
            }
            statement.setString(2, todo.getTitle());
            statement.setString(3, todo.getDescription());
            statement.setString(4, todo.getPriority());
            statement.setString(5, todo.getStatus());
            if (todo.getDueDate() == null) {
                statement.setObject(6, null);
            } else {
                statement.setDate(6, java.sql.Date.valueOf(todo.getDueDate()));
            }
            if (todo.getCompletedAt() == null) {
                statement.setObject(7, null);
            } else {
                statement.setTimestamp(7, Timestamp.valueOf(todo.getCompletedAt()));
            }
            statement.setInt(8, todo.getId());
            statement.setInt(9, todo.getUserId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int todoId, int userId) throws SQLException {
        String sql = "DELETE FROM todos WHERE id = ? AND user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, todoId);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int todoId) throws SQLException {
        String sql = "DELETE FROM todos WHERE id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, todoId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean toggleCompletion(int todoId, int userId, boolean completed) throws SQLException {
        String sql = "UPDATE todos SET status = ?, completed_at = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, completed ? "COMPLETED" : "PENDING");
            if (completed) {
                statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                statement.setObject(2, null);
            }
            statement.setInt(3, todoId);
            statement.setInt(4, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public Todo findById(int todoId, int userId) throws SQLException {
        String sql = "SELECT t.*, c.name AS category_name FROM todos t LEFT JOIN categories c ON c.id = t.category_id WHERE t.id = ? AND t.user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, todoId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapTodo(resultSet) : null;
            }
        }
    }

    public PageResult<Todo> findByUser(int userId, TodoFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT t.*, c.name AS category_name FROM todos t LEFT JOIN categories c ON c.id = t.category_id WHERE t.user_id = ?");
        List<Object> parameters = new ArrayList<>();
        parameters.add(userId);

        appendFilters(sql, parameters, filter);
        String orderClause = resolveOrderClause(filter);
        sql.append(orderClause);
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        int offset = (filter.getPage() - 1) * filter.getSize();
        parameters.add(offset);
        parameters.add(filter.getSize());

        List<Todo> todos = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            setParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    todos.add(mapTodo(resultSet));
                }
            }
        }

        long totalItems = countByUser(userId, filter);
        return new PageResult<>(todos, filter.getPage(), filter.getSize(), totalItems);
    }

    public List<Todo> findAllByUser(int userId) throws SQLException {
        TodoFilter filter = new TodoFilter();
        filter.setSize(5000);
        return findByUser(userId, filter).getItems();
    }

    public List<Todo> findRecentByUser(int userId, int limit) throws SQLException {
        String sql = "SELECT TOP (?) t.*, c.name AS category_name FROM todos t LEFT JOIN categories c ON c.id = t.category_id WHERE t.user_id = ? ORDER BY t.created_at DESC";
        List<Todo> todos = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    todos.add(mapTodo(resultSet));
                }
            }
        }
        return todos;
    }

    public long countByUser(int userId) throws SQLException {
        return countByUser(userId, null);
    }

    public long countCompletedByUser(int userId) throws SQLException {
        return countWithStatus(userId, "COMPLETED");
    }

    public long countPendingByUser(int userId) throws SQLException {
        return countWithStatus(userId, "PENDING");
    }

    public long countOverdueByUser(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM todos WHERE user_id = ? AND status = 'PENDING' AND due_date < CAST(CURRENT_DATE AS DATE)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        }
    }

    public List<Integer> countByPriorityForUser(int userId) throws SQLException {
        String sql = "SELECT priority, COUNT(*) AS total FROM todos WHERE user_id = ? GROUP BY priority";
        long low = 0;
        long medium = 0;
        long high = 0;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String priority = resultSet.getString("priority");
                    long total = resultSet.getLong("total");
                    if ("LOW".equalsIgnoreCase(priority)) {
                        low = total;
                    } else if ("MEDIUM".equalsIgnoreCase(priority)) {
                        medium = total;
                    } else if ("HIGH".equalsIgnoreCase(priority)) {
                        high = total;
                    }
                }
            }
        }
        return List.of((int) low, (int) medium, (int) high);
    }

    private long countByUser(int userId, TodoFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM todos t WHERE t.user_id = ?");
        List<Object> parameters = new ArrayList<>();
        parameters.add(userId);
        appendFilters(sql, parameters, filter);
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            setParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        }
    }

    private long countWithStatus(int userId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM todos WHERE user_id = ? AND status = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        }
    }

    private void appendFilters(StringBuilder sql, List<Object> parameters, TodoFilter filter) {
        if (filter == null) {
            return;
        }
        if (filter.getSearch() != null && !filter.getSearch().isBlank()) {
            sql.append(" AND (t.title LIKE ? OR t.description LIKE ?)");
            String searchTerm = "%" + filter.getSearch().trim() + "%";
            parameters.add(searchTerm);
            parameters.add(searchTerm);
        }
        if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
            sql.append(" AND t.status = ?");
            parameters.add(filter.getStatus().trim().toUpperCase());
        }
        if (filter.getPriority() != null && !filter.getPriority().isBlank()) {
            sql.append(" AND t.priority = ?");
            parameters.add(filter.getPriority().trim().toUpperCase());
        }
        if (filter.getCategoryId() != null) {
            sql.append(" AND t.category_id = ?");
            parameters.add(filter.getCategoryId());
        }
    }

    private String resolveOrderClause(TodoFilter filter) {
        String sortBy = filter == null || filter.getSortBy() == null ? "created_at" : filter.getSortBy();
        String sortDirection = filter == null || filter.getSortDirection() == null ? "DESC" : filter.getSortDirection().toUpperCase();
        String direction = "ASC".equals(sortDirection) ? "ASC" : "DESC";

        return switch (sortBy) {
            case "due_date" -> " ORDER BY t.due_date " + direction + ", t.created_at DESC";
            case "priority" -> " ORDER BY CASE t.priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END " + direction + ", t.created_at DESC";
            case "title" -> " ORDER BY t.title " + direction;
            case "status" -> " ORDER BY t.status " + direction + ", t.created_at DESC";
            default -> " ORDER BY t.created_at " + direction;
        };
    }

    private void setParameters(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            Object parameter = parameters.get(i);
            int index = i + 1;
            if (parameter instanceof Integer integer) {
                statement.setInt(index, integer);
            } else if (parameter instanceof Long longValue) {
                statement.setLong(index, longValue);
            } else if (parameter instanceof LocalDate localDate) {
                statement.setDate(index, java.sql.Date.valueOf(localDate));
            } else if (parameter instanceof LocalDateTime localDateTime) {
                statement.setTimestamp(index, Timestamp.valueOf(localDateTime));
            } else {
                statement.setObject(index, parameter);
            }
        }
    }

    private Todo mapTodo(ResultSet resultSet) throws SQLException {
        Todo todo = new Todo();
        todo.setId(resultSet.getInt("id"));
        todo.setUserId(resultSet.getInt("user_id"));
        todo.setCategoryId(getNullableInt(resultSet, "category_id"));
        todo.setCategoryName(resultSet.getString("category_name"));
        todo.setTitle(resultSet.getString("title"));
        todo.setDescription(resultSet.getString("description"));
        todo.setPriority(resultSet.getString("priority"));
        todo.setStatus(resultSet.getString("status"));
        todo.setDueDate(getLocalDate(resultSet, "due_date"));
        todo.setCompletedAt(getLocalDateTime(resultSet, "completed_at"));
        todo.setCreatedAt(getLocalDateTime(resultSet, "created_at"));
        todo.setUpdatedAt(getLocalDateTime(resultSet, "updated_at"));
        return todo;
    }
}
