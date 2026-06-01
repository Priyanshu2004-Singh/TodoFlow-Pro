package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.CategoryService;
import com.enterprise.todoapp.util.CsrfUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Creates, updates, and deletes todo categories.
 */
@WebServlet({"/categories", "/categories/*"})
public class CategoryServlet extends BaseServlet {

    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            SessionUtil.setFlashError(request, "Security token validation failed.");
            redirect(response, request, "/dashboard");
            return;
        }

        User user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }

        String action = request.getParameter("action");
        String redirectTarget = request.getHeader("Referer");
        if (redirectTarget == null || redirectTarget.isBlank()) {
            redirectTarget = request.getContextPath() + "/dashboard";
        }
        try {
            if ("create".equalsIgnoreCase(action)) {
                categoryService.createCategory(user.getId(), request.getParameter("name"), request.getParameter("description"));
                SessionUtil.setFlashSuccess(request, "Category created successfully.");
            } else if ("update".equalsIgnoreCase(action)) {
                categoryService.updateCategory(user.getId(), Integer.parseInt(request.getParameter("id")), request.getParameter("name"), request.getParameter("description"));
                SessionUtil.setFlashSuccess(request, "Category updated successfully.");
            } else if ("delete".equalsIgnoreCase(action)) {
                categoryService.deleteCategory(user.getId(), Integer.parseInt(request.getParameter("id")));
                SessionUtil.setFlashSuccess(request, "Category deleted successfully.");
            }
            response.sendRedirect(redirectTarget);
        } catch (IllegalArgumentException exception) {
            SessionUtil.setFlashError(request, exception.getMessage());
            response.sendRedirect(redirectTarget);
        } catch (SQLException exception) {
            throw new ServletException("Unable to process category", exception);
        }
    }
}
