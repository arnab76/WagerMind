package com.wagermind.controller;

import java.io.IOException;

import com.wagermind.exception.ValidationException;
import com.wagermind.service.AuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/duplicate-email-test")
public class DuplicateEmailTestServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String existingUsername = "duplicate_test_"
                + System.currentTimeMillis();

        String existingEmail = "testuser_1794301488543@example.com";

        String password = "Test@12345";

        try {
            authService.register(
                    existingUsername,
                    existingEmail,
                    password
            );

            response.getWriter().println(
                    "<h2>DUPLICATE EMAIL TEST FAILED!</h2>");
            response.getWriter().println(
                    "The system allowed an existing email.");

        } catch (ValidationException e) {

            response.getWriter().println(
                    "<h2>DUPLICATE EMAIL TEST PASSED!</h2>");
            response.getWriter().println(
                    "Existing email was rejected successfully.");
            response.getWriter().println(
                    "Message: " + e.getMessage());

        } catch (Exception e) {

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().println(
                    "TEST ERROR: " + e.getMessage());

            e.printStackTrace();
        }
    }
}