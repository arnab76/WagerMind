package com.wagermind.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.wagermind.dao.QuizHistoryDAO;
import com.wagermind.dao.DashboardStatsDAO;
import com.wagermind.model.QuizHistory;
import com.wagermind.model.DashboardStats;
import com.wagermind.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final QuizHistoryDAO quizHistoryDAO =
            new QuizHistoryDAO();

    private final DashboardStatsDAO dashboardStatsDAO =
            new DashboardStatsDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {

            // Load recent quiz activity
            List<QuizHistory> history =
                    quizHistoryDAO.getQuizHistory(user.getUserId());

            request.setAttribute("quizHistory", history);

            // Load dashboard statistics
            DashboardStats stats =
                    dashboardStatsDAO.getDashboardStats(
                            user.getUserId());

            request.setAttribute("dashboardStats", stats);

            // Display dashboard
            request.getRequestDispatcher("/dashboard.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load dashboard data.", e);
        }
    }
}