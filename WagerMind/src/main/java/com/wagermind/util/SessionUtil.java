package com.wagermind.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class SessionUtil {

    private SessionUtil() {
        // Prevent object creation.
    }

    /**
     * Returns the current session without creating a new session.
     */
    public static HttpSession getSession(HttpServletRequest request) {

        if (request == null) {
            return null;
        }

        return request.getSession(false);
    }

    /**
     * Checks whether a user is logged in.
     */
    public static boolean isLoggedIn(HttpServletRequest request) {

        HttpSession session = getSession(request);

        if (session == null) {
            return false;
        }

        return session.getAttribute(Constants.SESSION_USER_ID) != null;
    }

    /**
     * Retrieves the logged-in user's ID.
     */
    public static Integer getUserId(HttpServletRequest request) {

        HttpSession session = getSession(request);

        if (session == null) {
            return null;
        }

        Object userId = session.getAttribute(
                Constants.SESSION_USER_ID
        );

        if (userId instanceof Integer) {
            return (Integer) userId;
        }

        if (userId instanceof Number) {
            return ((Number) userId).intValue();
        }

        return null;
    }

    /**
     * Retrieves the logged-in username.
     */
    public static String getUsername(HttpServletRequest request) {

        HttpSession session = getSession(request);

        if (session == null) {
            return null;
        }

        Object username = session.getAttribute(
                Constants.SESSION_USERNAME
        );

        return username instanceof String
                ? (String) username
                : null;
    }

    /**
     * Retrieves the logged-in user's role.
     */
    public static String getRole(HttpServletRequest request) {

        HttpSession session = getSession(request);

        if (session == null) {
            return null;
        }

        Object role = session.getAttribute(
                Constants.SESSION_ROLE
        );

        return role instanceof String
                ? (String) role
                : null;
    }

    /**
     * Checks whether the logged-in user is an administrator.
     */
    public static boolean isAdmin(HttpServletRequest request) {

        String role = getRole(request);

        return role != null
                && Constants.ROLE_ADMIN.equalsIgnoreCase(role);
    }

    /**
     * Checks whether the logged-in user has a normal user role.
     */
    public static boolean isUser(HttpServletRequest request) {

        String role = getRole(request);

        return role != null
                && Constants.ROLE_USER.equalsIgnoreCase(role);
    }

    /**
     * Invalidates the current session.
     */
    public static void logout(HttpServletRequest request) {

        HttpSession session = getSession(request);

        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Creates a new authenticated session.
     *
     * Call this after successful login.
     */
    public static void createUserSession(
            HttpServletRequest request,
            Integer userId,
            String username,
            String role) {

        if (request == null || userId == null
                || username == null || role == null) {

            throw new IllegalArgumentException(
                    "Session information cannot be null."
            );
        }

        // Invalidate the old session to prevent session fixation.
        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = request.getSession(true);

        newSession.setAttribute(
                Constants.SESSION_USER_ID,
                userId
        );

        newSession.setAttribute(
                Constants.SESSION_USERNAME,
                username
        );

        newSession.setAttribute(
                Constants.SESSION_ROLE,
                role
        );

        newSession.setMaxInactiveInterval(30 * 60);
    }
}