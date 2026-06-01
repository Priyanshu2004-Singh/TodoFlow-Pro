package com.enterprise.todoapp.service;

import com.enterprise.todoapp.dao.CategoryDAO;
import com.enterprise.todoapp.dao.UserDAO;
import com.enterprise.todoapp.model.Category;
import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.util.PasswordUtil;
import com.enterprise.todoapp.util.ValidationUtil;
import com.enterprise.todoapp.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Handles registration, login, and remember-me authentication.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public User register(String fullName, String username, String email, String password, String confirmPassword) throws SQLException {
        validateRegistration(fullName, username, email, password, confirmPassword);

        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email already exists.");
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setUsername(username.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRoleName("USER");
        user.setActive(true);

        int userId = userDAO.create(user);
        user.setId(userId);
        insertUserRole(userId, "USER");
        createDefaultCategories(userId);
        return user;
    }

    public User authenticate(String loginId, String password) throws SQLException {
        if (ValidationUtil.isBlank(loginId) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        User user = userDAO.findByUsername(loginId.trim());
        if (user == null) {
            user = userDAO.findByEmail(loginId.trim().toLowerCase());
        }
        if (user == null || !user.isActive()) {
            throw new IllegalArgumentException("Invalid credentials or inactive account.");
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials or inactive account.");
        }

        userDAO.updateLastLogin(user.getId());
        return userDAO.findById(user.getId());
    }

    public User restoreFromRememberToken(String token) throws SQLException {
        if (ValidationUtil.isBlank(token)) {
            return null;
        }
        return userDAO.findByRememberToken(token.trim());
    }

    public String createRememberToken(int userId) throws SQLException {
        String token = UUID.randomUUID().toString();
        userDAO.updateRememberToken(userId, token);
        return token;
    }

    public void clearRememberToken(int userId) throws SQLException {
        userDAO.clearRememberToken(userId);
    }

    public User updateProfile(int userId, String fullName, String username, String email) throws SQLException {
        if (ValidationUtil.isBlank(fullName) || ValidationUtil.isBlank(username) || ValidationUtil.isBlank(email)) {
            throw new IllegalArgumentException("Profile fields are required.");
        }
        User existing = userDAO.findById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("User not found.");
        }
        User byUsername = userDAO.findByUsername(username.trim());
        if (byUsername != null && !byUsername.getId().equals(userId)) {
            throw new IllegalArgumentException("Username already exists.");
        }
        User byEmail = userDAO.findByEmail(email.trim().toLowerCase());
        if (byEmail != null && !byEmail.getId().equals(userId)) {
            throw new IllegalArgumentException("Email already exists.");
        }
        existing.setFullName(fullName.trim());
        existing.setUsername(username.trim());
        existing.setEmail(email.trim().toLowerCase());
        userDAO.updateProfile(existing);
        return userDAO.findById(userId);
    }

    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword) throws SQLException {
        if (ValidationUtil.isBlank(currentPassword) || ValidationUtil.isBlank(newPassword) || ValidationUtil.isBlank(confirmPassword)) {
            throw new IllegalArgumentException("All password fields are required.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New passwords do not match.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            throw new IllegalArgumentException("Password must be at least 8 characters and include upper, lower, and numeric characters.");
        }
        User user = userDAO.findById(userId);
        if (user == null || !PasswordUtil.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        userDAO.updatePassword(userId, PasswordUtil.hash(newPassword));
    }

    private void validateRegistration(String fullName, String username, String email, String password, String confirmPassword) {
        if (ValidationUtil.isBlank(fullName) || ValidationUtil.isBlank(username) || ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("All fields are required.");
        }
        if (!ValidationUtil.isEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters and include upper, lower, and numeric characters.");
        }
    }

    private void insertUserRole(int userId, String roleName) throws SQLException {
        String sql = "INSERT INTO user_roles (user_id, role_name, created_at) VALUES (?, ?, SYSDATETIME())";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, roleName);
            statement.executeUpdate();
        }
    }

    private void createDefaultCategories(int userId) throws SQLException {
        if (!categoryDAO.findByUserId(userId).isEmpty()) {
            return;
        }
        createCategory(userId, "General", "Default category for uncategorized work");
        createCategory(userId, "Work", "Work related tasks");
        createCategory(userId, "Personal", "Personal tasks and reminders");
    }

    private void createCategory(int userId, String name, String description) throws SQLException {
        Category category = new Category();
        category.setUserId(userId);
        category.setName(name);
        category.setDescription(description);
        categoryDAO.create(category);
    }
}
