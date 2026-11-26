package com.wagermind.service;

import com.wagermind.dao.UserDAO;
import com.wagermind.exception.ValidationException;
import com.wagermind.model.User;
import com.wagermind.util.PasswordUtil;
import com.wagermind.util.ValidationUtil;

import java.security.GeneralSecurityException;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new user.
     *
     * @param username username
     * @param email email address
     * @param password plain-text password
     * @return registered user ID
     */
    public User register(String username, String email, String password) {

        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim().toLowerCase();

        if (!ValidationUtil.isValidUsername(username)) {
            throw new ValidationException(
                    "Username must contain 3 to 30 valid characters.");
        }

        if (!ValidationUtil.isValidEmail(email)) {
            throw new ValidationException(
                    "Please enter a valid email address.");
        }

        if (!ValidationUtil.isValidPassword(password)) {
            throw new ValidationException(
                    "Password must be between 8 and 128 characters.");
        }

        if (userDAO.usernameExists(username)) {
            throw new ValidationException(
                    "This username is already registered.");
        }

        if (userDAO.emailExists(email)) {
            throw new ValidationException(
                    "This email address is already registered.");
        }

        try {
            String passwordHash = PasswordUtil.hashPassword(password);

            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPasswordHash(passwordHash);
            user.setRole("USER");
            user.setStatus("ACTIVE");

            return userDAO.createUser(user);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Unable to securely process the password.", e);
        }
    }

    /**
     * Authenticates a user using email and password.
     *
     * @param email registered email
     * @param password submitted password
     * @return authenticated user
     */
    public User login(String email, String password) {

        if (email == null || email.isBlank()) {
            throw new ValidationException(
                    "Email address is required.");
        }

        if (password == null || password.isEmpty()) {
            throw new ValidationException(
                    "Password is required.");
        }

        String normalizedEmail = email.trim().toLowerCase();

        User user = userDAO.findByEmail(normalizedEmail);

        if (user == null) {
            throw new ValidationException(
                    "Invalid email or password.");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ValidationException(
                    "Your account is not active. Please contact the administrator.");
        }

        boolean passwordMatches =
                PasswordUtil.verifyPassword(
                        password, user.getPasswordHash());

        if (!passwordMatches) {
            throw new ValidationException(
                    "Invalid email or password.");
        }

        return user;
    }

    /**
     * Checks whether a username is available.
     *
     * @param username username to check
     * @return true if available
     */
    public boolean isUsernameAvailable(String username) {

        if (username == null || !ValidationUtil.isValidUsername(username.trim())) {
            return false;
        }

        return !userDAO.usernameExists(username.trim());
    }

    /**
     * Checks whether an email address is available.
     *
     * @param email email to check
     * @return true if available
     */
    public boolean isEmailAvailable(String email) {

        if (email == null || !ValidationUtil.isValidEmail(email.trim())) {
            return false;
        }

        return !userDAO.emailExists(email.trim().toLowerCase());
    }
}