package com.wagermind.controller;

import java.io.IOException;

import com.wagermind.model.User;
import com.wagermind.service.AuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/user-registration-test")
public class UserRegistrationTestServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String username = "testuser_" + System.currentTimeMillis();
        String email = username + "@example.com";
        String password = "Test@12345";

        try {
            User savedUser = authService.register(
                    username, email, password);

            if (savedUser != null && savedUser.getUserId() > 0) {
                response.getWriter().println(
                        "<h2>USER REGISTRATION TEST PASSED!</h2>");
                response.getWriter().println(
                        "Generated user ID: " + savedUser.getUserId());
                response.getWriter().println(
                        "Test username: " + username);
                response.getWriter().println(
                        "Test email: " + email);
            } else {
                response.getWriter().println(
                        "USER REGISTRATION FAILED!");
            }

        } catch (Exception e) {
            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println(
                    "TEST FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}