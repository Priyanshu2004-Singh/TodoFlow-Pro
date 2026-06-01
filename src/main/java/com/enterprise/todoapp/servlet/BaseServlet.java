package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.util.FlashUtil;
import com.enterprise.todoapp.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Common servlet helpers for view forwarding and session access.
 */
public abstract class BaseServlet extends HttpServlet {

    protected void forward(HttpServletRequest request, HttpServletResponse response, String viewPath) throws ServletException, IOException {
        FlashUtil.consume(request);
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    protected void redirect(HttpServletResponse response, HttpServletRequest request, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    protected User currentUser(HttpServletRequest request) {
        return SessionUtil.getCurrentUser(request);
    }
}
