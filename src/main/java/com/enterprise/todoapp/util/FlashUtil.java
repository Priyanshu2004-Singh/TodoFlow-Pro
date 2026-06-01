package com.enterprise.todoapp.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Moves flash messages from the session into request scope.
 */
public final class FlashUtil {

    private FlashUtil() {
    }

    public static void consume(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute(SessionUtil.FLASH_SUCCESS);
        Object error = session.getAttribute(SessionUtil.FLASH_ERROR);
        if (success != null) {
            request.setAttribute(SessionUtil.FLASH_SUCCESS, success);
            session.removeAttribute(SessionUtil.FLASH_SUCCESS);
        }
        if (error != null) {
            request.setAttribute(SessionUtil.FLASH_ERROR, error);
            session.removeAttribute(SessionUtil.FLASH_ERROR);
        }
    }
}
