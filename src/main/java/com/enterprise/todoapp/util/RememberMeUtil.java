package com.enterprise.todoapp.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cookie helpers for remember-me authentication.
 */
public final class RememberMeUtil {

    private RememberMeUtil() {
    }

    public static void addRememberMeCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(SessionUtil.REMEMBER_ME_COOKIE, token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 30);
        response.addCookie(cookie);
    }

    public static void clearRememberMeCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(SessionUtil.REMEMBER_ME_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
