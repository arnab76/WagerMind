package com.wagermind.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.wagermind.dao.QuizHistoryDAO;
import com.wagermind.model.QuizHistory;
import com.wagermind.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/quiz-history")
public class QuizHistoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final QuizHistoryDAO quizHistoryDAO =
            new QuizHistoryDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            List<QuizHistory> history =
                    quizHistoryDAO.getQuizHistory(user.getUserId());

            request.setAttribute("quizHistory", history);

            request.getRequestDispatcher("/quiz-history.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to retrieve quiz history.", e
            );
        }
    }
}