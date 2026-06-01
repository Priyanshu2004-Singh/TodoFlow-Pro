package com.enterprise.todoapp.service;

import com.enterprise.todoapp.dao.CategoryDAO;
import com.enterprise.todoapp.model.Category;
import com.enterprise.todoapp.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * Encapsulates category management rules.
 */
public class CategoryService {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getCategories(int userId) throws SQLException {
        return categoryDAO.findByUserId(userId);
    }

    public Category createCategory(int userId, String name, String description) throws SQLException {
        if (ValidationUtil.isBlank(name)) {
            throw new IllegalArgumentException("Category name is required.");
        }
        Category existing = categoryDAO.findByUserId(userId).stream()
                .filter(category -> category.getName().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            throw new IllegalArgumentException("Category already exists.");
        }
        Category category = new Category();
        category.setUserId(userId);
        category.setName(name.trim());
        category.setDescription(description == null ? null : description.trim());
        category.setId(categoryDAO.create(category));
        return category;
    }

    public Category updateCategory(int userId, int categoryId, String name, String description) throws SQLException {
        if (ValidationUtil.isBlank(name)) {
            throw new IllegalArgumentException("Category name is required.");
        }
        Category category = categoryDAO.findById(categoryId, userId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found.");
        }
        category.setName(name.trim());
        category.setDescription(description == null ? null : description.trim());
        categoryDAO.update(category);
        return category;
    }

    public boolean deleteCategory(int userId, int categoryId) throws SQLException {
        return categoryDAO.delete(categoryId, userId);
    }
}
