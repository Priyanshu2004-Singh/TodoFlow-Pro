package com.enterprise.todoapp.filter;

import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.AuthService;
import com.enterprise.todoapp.util.CsrfUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Protects authenticated areas and restores sessions from remember-me cookies.
 */
@WebFilter(urlPatterns = {"/dashboard", "/todos/*", "/profile", "/admin/*"})
public class AuthFilter implements Filter {

    private final AuthService authService = new AuthService();

    @Override
    public void init(FilterConfig filterConfig) {
        // No-op
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute(SessionUtil.CURRENT_USER);
        if (currentUser == null) {
            currentUser = restoreRememberedUser(httpRequest);
        }

        if (currentUser == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        if (session == null) {
            session = httpRequest.getSession(true);
        }
        session.setAttribute(SessionUtil.CURRENT_USER, currentUser);
        CsrfUtil.ensureToken(session);
        chain.doFilter(request, response);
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
                    return null;
                }
            }
        }
        return null;
    }
}
