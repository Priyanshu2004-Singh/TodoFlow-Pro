package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.dto.DashboardStats;
import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.CategoryService;
import com.enterprise.todoapp.service.DashboardService;
import com.enterprise.todoapp.service.TodoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Displays the authenticated user dashboard.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    private final DashboardService dashboardService = new DashboardService();
    private final TodoService todoService = new TodoService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }

        try {
            DashboardStats stats = dashboardService.getDashboardStats(user.getId());
            request.setAttribute("stats", stats);
            request.setAttribute("priorityCounts", todoService.countByPriority(user.getId()));
            request.setAttribute("categories", categoryService.getCategories(user.getId()));
            request.setAttribute("user", user);
            forward(request, response, "/WEB-INF/views/dashboard.jsp");
        } catch (SQLException exception) {
            throw new ServletException("Unable to load dashboard", exception);
        }
    }
}
