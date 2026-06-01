package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.AuthService;
import com.enterprise.todoapp.util.RememberMeUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Logs users out and clears remember-me state.
 */
@WebServlet("/logout")
public class LogoutServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = currentUser(request);
        if (currentUser != null) {
            try {
                authService.clearRememberToken(currentUser.getId());
            } catch (SQLException exception) {
                throw new ServletException("Unable to clear remember token", exception);
            }
        }
        RememberMeUtil.clearRememberMeCookie(response);
        SessionUtil.clear(request);
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }
}
