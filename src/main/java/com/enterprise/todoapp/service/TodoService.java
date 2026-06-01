package com.enterprise.todoapp.service;

import com.enterprise.todoapp.dao.TodoDAO;
import com.enterprise.todoapp.dto.PageResult;
import com.enterprise.todoapp.dto.TodoFilter;
import com.enterprise.todoapp.model.Todo;
import com.enterprise.todoapp.util.CsvUtil;
import com.enterprise.todoapp.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Todo business rules and helper methods.
 */
public class TodoService {

    private final TodoDAO todoDAO = new TodoDAO();

    public Todo createTodo(int userId, Integer categoryId, String title, String description, String priority, LocalDate dueDate) throws SQLException {
        validateTodo(title, priority);
        Todo todo = new Todo();
        todo.setUserId(userId);
        todo.setCategoryId(categoryId);
        todo.setTitle(title.trim());
        todo.setDescription(description == null ? null : description.trim());
        todo.setPriority(priority == null ? "MEDIUM" : priority.trim().toUpperCase());
        todo.setStatus("PENDING");
        todo.setDueDate(dueDate);
        todo.setId(todoDAO.create(todo));
        return todo;
    }

    public Todo updateTodo(int userId, int todoId, Integer categoryId, String title, String description, String priority, String status, LocalDate dueDate) throws SQLException {
        validateTodo(title, priority);
        Todo todo = todoDAO.findById(todoId, userId);
        if (todo == null) {
            throw new IllegalArgumentException("Todo not found.");
        }
        todo.setCategoryId(categoryId);
        todo.setTitle(title.trim());
        todo.setDescription(description == null ? null : description.trim());
        todo.setPriority(priority == null ? "MEDIUM" : priority.trim().toUpperCase());
        todo.setStatus(status == null ? "PENDING" : status.trim().toUpperCase());
        todo.setDueDate(dueDate);
        todo.setCompletedAt("COMPLETED".equalsIgnoreCase(todo.getStatus()) ? LocalDateTime.now() : null);
        todoDAO.update(todo);
        return todo;
    }

    public boolean deleteTodo(int userId, int todoId) throws SQLException {
        return todoDAO.delete(todoId, userId);
    }

    public boolean markComplete(int userId, int todoId) throws SQLException {
        return todoDAO.toggleCompletion(todoId, userId, true);
    }

    public boolean markIncomplete(int userId, int todoId) throws SQLException {
        return todoDAO.toggleCompletion(todoId, userId, false);
    }

    public Todo getTodo(int userId, int todoId) throws SQLException {
        return todoDAO.findById(todoId, userId);
    }

    public PageResult<Todo> listTodos(int userId, TodoFilter filter) throws SQLException {
        return todoDAO.findByUser(userId, filter);
    }

    public List<Todo> listAllTodos(int userId) throws SQLException {
        return todoDAO.findAllByUser(userId);
    }

    public String exportTodosToCsv(int userId) throws SQLException {
        return CsvUtil.buildTodoCsv(listAllTodos(userId));
    }

    public long countTodos(int userId) throws SQLException {
        return todoDAO.countByUser(userId);
    }

    public long countCompleted(int userId) throws SQLException {
        return todoDAO.countCompletedByUser(userId);
    }

    public long countPending(int userId) throws SQLException {
        return todoDAO.countPendingByUser(userId);
    }

    public long countOverdue(int userId) throws SQLException {
        return todoDAO.countOverdueByUser(userId);
    }

    public List<Integer> countByPriority(int userId) throws SQLException {
        return todoDAO.countByPriorityForUser(userId);
    }

    private void validateTodo(String title, String priority) {
        if (ValidationUtil.isBlank(title)) {
            throw new IllegalArgumentException("Todo title is required.");
        }
        if (!ValidationUtil.isBlank(priority)) {
            String normalized = priority.trim().toUpperCase();
            if (!normalized.equals("LOW") && !normalized.equals("MEDIUM") && !normalized.equals("HIGH")) {
                throw new IllegalArgumentException("Priority must be LOW, MEDIUM, or HIGH.");
            }
        }
    }
}
