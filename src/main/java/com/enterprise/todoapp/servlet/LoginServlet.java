package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.AuthService;
import com.enterprise.todoapp.util.CsrfUtil;
import com.enterprise.todoapp.util.RememberMeUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles user login and remember-me session restoration.
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = currentUser(request);
        if (currentUser != null) {
            redirect(response, request, "/dashboard");
            return;
        }

        User rememberedUser = restoreRememberedUser(request);
        if (rememberedUser != null) {
            SessionUtil.setCurrentUser(request, rememberedUser);
            CsrfUtil.ensureToken(request.getSession(true));
            redirect(response, request, "/dashboard");
            return;
        }

        CsrfUtil.ensureToken(request.getSession(true));
        forward(request, response, "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            SessionUtil.setFlashError(request, "Security token validation failed.");
            redirect(response, request, "/login");
            return;
        }

        String loginId = request.getParameter("loginId");
        String password = request.getParameter("password");
        boolean rememberMe = request.getParameter("rememberMe") != null;

        try {
            User user = authService.authenticate(loginId, password);
            SessionUtil.setCurrentUser(request, user);
            if (rememberMe) {
                String token = authService.createRememberToken(user.getId());
                RememberMeUtil.addRememberMeCookie(response, token);
            }
            CsrfUtil.ensureToken(request.getSession(true));
            SessionUtil.setFlashSuccess(request, "Welcome back, " + user.getFullName() + ".");
            redirect(response, request, "/dashboard");
        } catch (IllegalArgumentException exception) {
            SessionUtil.setFlashError(request, exception.getMessage());
            redirect(response, request, "/login");
        } catch (SQLException exception) {
            exception.printStackTrace();
            SessionUtil.setFlashError(request, "Database is unavailable right now. Please start SQL Server and try again.");
            redirect(response, request, "/login");
        }
    }

    private User restoreRememberedUser(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (SessionUtil.REMEMBER_ME_COOKIE.equals(cookie.getName())) {
                try {
                    return authService.restoreFromRememberToken(cookie.getValue());
                } catch (SQLException exception) {
                    exception.printStackTrace();
                    return null;
                }
            }
        }
        return null;
    }
}
