package com.wagermind.controller;

import java.io.IOException;

import com.wagermind.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/session-check")
public class SessionCheckServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.getWriter().println("ACCESS DENIED!");
            response.getWriter().println("No active session found.");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            response.getWriter().println("ACCESS DENIED!");
            response.getWriter().println("User is not logged in.");
            return;
        }

        response.getWriter().println("SESSION CHECK PASSED!");
        response.getWriter().println("User ID: " + user.getUserId());
    }
}