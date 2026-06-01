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
 * Handles user registration.
 */
@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        CsrfUtil.ensureToken(request.getSession(true));
        forward(request, response, "/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            SessionUtil.setFlashError(request, "Security token validation failed.");
            redirect(response, request, "/register");
            return;
        }

        try {
            User user = authService.register(
                    request.getParameter("fullName"),
                    request.getParameter("username"),
                    request.getParameter("email"),
                    request.getParameter("password"),
                    request.getParameter("confirmPassword")
            );
            SessionUtil.setFlashSuccess(request, "Account created for " + user.getUsername() + ". Please log in.");
            redirect(response, request, "/login");
        } catch (IllegalArgumentException exception) {
            SessionUtil.setFlashError(request, exception.getMessage());
            redirect(response, request, "/register");
        } catch (SQLException exception) {
            throw new ServletException("Unable to register user", exception);
        }
    }
}
