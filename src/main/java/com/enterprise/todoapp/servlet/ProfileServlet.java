package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.AuthService;
import com.enterprise.todoapp.util.CsrfUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Displays and updates the authenticated user's profile.
 */
@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }
        request.setAttribute("profileUser", user);
        forward(request, response, "/WEB-INF/views/profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            SessionUtil.setFlashError(request, "Security token validation failed.");
            redirect(response, request, "/profile");
            return;
        }

        User user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("update-profile".equalsIgnoreCase(action)) {
                User updated = authService.updateProfile(user.getId(), request.getParameter("fullName"), request.getParameter("username"), request.getParameter("email"));
                SessionUtil.setCurrentUser(request, updated);
                SessionUtil.setFlashSuccess(request, "Profile updated successfully.");
            } else if ("change-password".equalsIgnoreCase(action)) {
                authService.changePassword(user.getId(), request.getParameter("currentPassword"), request.getParameter("newPassword"), request.getParameter("confirmPassword"));
                SessionUtil.setFlashSuccess(request, "Password changed successfully.");
            }
            redirect(response, request, "/profile");
        } catch (IllegalArgumentException exception) {
            SessionUtil.setFlashError(request, exception.getMessage());
            redirect(response, request, "/profile");
        } catch (SQLException exception) {
            throw new ServletException("Unable to update profile", exception);
        }
    }
}
