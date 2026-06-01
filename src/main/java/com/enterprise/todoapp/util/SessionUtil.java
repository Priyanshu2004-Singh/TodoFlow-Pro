package com.enterprise.todoapp.util;

import com.enterprise.todoapp.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Session access helper methods.
 */
public final class SessionUtil {

    public static final String CURRENT_USER = "currentUser";
    public static final String REMEMBER_ME_COOKIE = "TODO_REMEMBER_ME";
    public static final String FLASH_SUCCESS = "flashSuccess";
    public static final String FLASH_ERROR = "flashError";

    private SessionUtil() {
    }

    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(CURRENT_USER);
        return value instanceof User user ? user : null;
    }

    public static void setCurrentUser(HttpServletRequest request, User user) {
        request.getSession(true).setAttribute(CURRENT_USER, user);
    }

    public static void clear(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    public static void setFlashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_ERROR, message);
    }
}
