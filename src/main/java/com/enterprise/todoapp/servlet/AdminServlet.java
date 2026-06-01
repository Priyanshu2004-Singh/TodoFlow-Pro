package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.dto.AdminStats;
import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.AdminService;
import com.enterprise.todoapp.util.CsrfUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Admin dashboard and user administration endpoints.
 */
@WebServlet({"/admin/dashboard", "/admin/delete-user"})
public class AdminServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user == null || user.getRoleName() == null || !"ADMIN".equalsIgnoreCase(user.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            AdminStats stats = adminService.getAdminStats();
            request.setAttribute("adminStats", stats);
            forward(request, response, "/WEB-INF/views/admin/admin-dashboard.jsp");
        } catch (SQLException exception) {
            throw new ServletException("Unable to load admin dashboard", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            SessionUtil.setFlashError(request, "Security token validation failed.");
            redirect(response, request, "/admin/dashboard");
            return;
        }
        User user = currentUser(request);
        if (user == null || user.getRoleName() == null || !"ADMIN".equalsIgnoreCase(user.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            if (user.getId().equals(userId)) {
                SessionUtil.setFlashError(request, "You cannot delete your own account.");
            } else if (adminService.deleteUser(userId)) {
                SessionUtil.setFlashSuccess(request, "User deleted successfully.");
            } else {
                SessionUtil.setFlashError(request, "User could not be deleted.");
            }
            redirect(response, request, "/admin/dashboard");
        } catch (NumberFormatException exception) {
            SessionUtil.setFlashError(request, "Invalid user id.");
            redirect(response, request, "/admin/dashboard");
        } catch (SQLException exception) {
            throw new ServletException("Unable to delete user", exception);
        }
    }
}
