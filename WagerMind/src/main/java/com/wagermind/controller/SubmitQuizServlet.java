package com.wagermind.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import com.wagermind.model.User;
import com.wagermind.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/submit-quiz")
public class SubmitQuizServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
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

        String generatedQuiz =
                (String) session.getAttribute("generatedQuiz");

        if (generatedQuiz == null) {
            response.sendRedirect(
                    request.getContextPath() + "/dashboard");
            return;
        }

        // Prevent accidental duplicate submissions
        if (Boolean.TRUE.equals(session.getAttribute("quizSubmitted"))) {
            response.sendRedirect(
                    request.getContextPath() + "/quiz-result.jsp");
            return;
        }

        try {
            JsonObject quiz = JsonParser.parseString(generatedQuiz)
                    .getAsJsonObject();

            JsonArray questions = quiz.getAsJsonArray("questions");

            if (questions == null || questions.size() == 0) {
                throw new ServletException("No quiz questions found.");
            }

            int score = 0;
            int total = questions.size();
            int unanswered = 0;

            // Calculate score
            for (int i = 0; i < total; i++) {

                JsonObject question =
                        questions.get(i).getAsJsonObject();

                String correctAnswer =
                        question.get("answer").getAsString();

                String selectedAnswer =
                        request.getParameter("answer_" + i);

                if (selectedAnswer == null ||
                    selectedAnswer.trim().isEmpty()) {

                    unanswered++;

                } else if (correctAnswer.equalsIgnoreCase(
                        selectedAnswer.trim())) {

                    score++;
                }
            }

            int incorrect = total - score - unanswered;

            double percentage = (score * 100.0) / total;

            String category =
                    (String) session.getAttribute("quizCategory");

            String difficulty =
                    (String) session.getAttribute("quizDifficulty");

            Integer timer =
                    (Integer) session.getAttribute("quizTimer");

            if (category == null || difficulty == null || timer == null) {
                throw new ServletException(
                        "Quiz configuration is missing from the session.");
            }

            String normalizedDifficulty =
                    difficulty.trim().toUpperCase();

            if (!normalizedDifficulty.equals("EASY") &&
                !normalizedDifficulty.equals("MEDIUM") &&
                !normalizedDifficulty.equals("HARD")) {

                throw new ServletException("Invalid quiz difficulty.");
            }

            int userId = user.getUserId();

            int quizId;
            int attemptId;

            // Database transaction
            try (Connection connection = DBConnection.getConnection()) {

                connection.setAutoCommit(false);

                try {

                    // 1. Find or create category
                    long categoryId;

                    String categorySQL =
                            "INSERT INTO categories (category_name) " +
                            "VALUES (?) " +
                            "ON CONFLICT (category_name) " +
                            "DO UPDATE SET category_name = EXCLUDED.category_name " +
                            "RETURNING category_id";

                    try (PreparedStatement ps =
                            connection.prepareStatement(categorySQL)) {

                        ps.setString(1, category);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            categoryId = rs.getLong("category_id");
                        }
                    }

                    // 2. Save quiz
                    String quizSQL =
                            "INSERT INTO quizzes " +
                            "(user_id, category_id, title, quiz_mode, " +
                            "difficulty, question_count) " +
                            "VALUES (?, ?, ?, 'CATEGORY', ?, ?) " +
                            "RETURNING quiz_id";

                    try (PreparedStatement ps =
                            connection.prepareStatement(quizSQL)) {

                        ps.setInt(1, userId);
                        ps.setLong(2, categoryId);
                        ps.setString(3, category + " Quiz");
                        ps.setString(4, normalizedDifficulty);
                        ps.setInt(5, total);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            quizId = rs.getInt("quiz_id");
                        }
                    }

                    // 3. Save generated questions
                    String questionSQL =
                            "INSERT INTO questions " +
                            "(quiz_id, question_type, question_text, " +
                            "options_json, answer_json, marks, " +
                            "review_status, difficulty) " +
                            "VALUES (?, 'MCQ', ?, ?::jsonb, ?::jsonb, " +
                            "10, 'APPROVED', ?) " +
                            "RETURNING question_id";

                    // 4. Create quiz attempt
                    double maxScore = total * 10.0;
                    double actualScore = score * 10.0;

                    String attemptSQL =
                            "INSERT INTO quiz_attempts " +
                            "(quiz_id, user_id, started_at, submitted_at, " +
                            "status, score, max_score, accuracy) " +
                            "VALUES (?, ?, CURRENT_TIMESTAMP, " +
                            "CURRENT_TIMESTAMP, 'COMPLETED', ?, ?, ?) " +
                            "RETURNING attempt_id";

                    try (PreparedStatement attemptPS =
                            connection.prepareStatement(attemptSQL)) {

                        attemptPS.setInt(1, quizId);
                        attemptPS.setInt(2, userId);
                        attemptPS.setBigDecimal(
                                3, BigDecimal.valueOf(actualScore));
                        attemptPS.setBigDecimal(
                                4, BigDecimal.valueOf(maxScore));
                        attemptPS.setBigDecimal(
                                5, BigDecimal.valueOf(percentage));

                        try (ResultSet rs = attemptPS.executeQuery()) {
                            rs.next();
                            attemptId = rs.getInt("attempt_id");
                        }
                    }

                    // 5. Save questions and submitted answers
                    String answerSQL =
                            "INSERT INTO attempt_answers " +
                            "(attempt_id, question_id, user_answer_json, " +
                            "is_correct, marks_awarded, answered_at) " +
                            "VALUES (?, ?, ?::jsonb, ?, ?, CURRENT_TIMESTAMP)";

                    for (int i = 0; i < total; i++) {

                        JsonObject question =
                                questions.get(i).getAsJsonObject();

                        String questionText =
                                question.get("question").getAsString();

                        String correctAnswer =
                                question.get("answer").getAsString();

                        // Corrected options handling
                        com.google.gson.JsonElement optionsElement =
                                question.get("options");

                        if (optionsElement == null || optionsElement.isJsonNull()) {
                            throw new ServletException("Question options are missing.");
                        }

                        String optionsJson = optionsElement.toString();

                        String selectedAnswer =
                                request.getParameter("answer_" + i);

                        boolean isCorrect =
                                selectedAnswer != null &&
                                correctAnswer.equalsIgnoreCase(selectedAnswer.trim());

                        // Save question
                        int questionId;

                        try (PreparedStatement questionPS =
                                connection.prepareStatement(questionSQL)) {

                            questionPS.setInt(1, quizId);
                            questionPS.setString(2, questionText);
                            questionPS.setString(3, optionsJson);

                            questionPS.setString(
                                    4, new JsonPrimitive(correctAnswer).toString());

                            questionPS.setString(5, normalizedDifficulty);

                            try (ResultSet rs = questionPS.executeQuery()) {
                                rs.next();
                                questionId = rs.getInt("question_id");
                            }
                        }

                        // Save submitted answer
                        try (PreparedStatement answerPS =
                                connection.prepareStatement(answerSQL)) {

                            answerPS.setInt(1, attemptId);
                            answerPS.setInt(2, questionId);

                            if (selectedAnswer == null ||
                                selectedAnswer.trim().isEmpty()) {

                                answerPS.setNull(3, java.sql.Types.VARCHAR);

                            } else {

                                answerPS.setString(
                                        3, new JsonPrimitive(
                                                selectedAnswer.trim()).toString());
                            }

                            answerPS.setBoolean(4, isCorrect);

                            answerPS.setBigDecimal(
                                    5, BigDecimal.valueOf(isCorrect ? 10.0 : 0.0));

                            answerPS.executeUpdate();
                        }
                    }
                    // 6. Save final quiz result
                    String resultSQL =
                            "INSERT INTO quiz_results " +
                            "(attempt_id, user_id, score, percentage, " +
                            "correct_count, wrong_count, unanswered_count, " +
                            "completed_at) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, " +
                            "CURRENT_TIMESTAMP)";

                    try (PreparedStatement resultPS =
                            connection.prepareStatement(resultSQL)) {

                        resultPS.setInt(1, attemptId);
                        resultPS.setInt(2, userId);

                        resultPS.setBigDecimal(
                                3, BigDecimal.valueOf(actualScore));

                        resultPS.setBigDecimal(
                                4, BigDecimal.valueOf(percentage));

                        resultPS.setInt(5, score);
                        resultPS.setInt(6, incorrect);
                        resultPS.setInt(7, unanswered);

                        resultPS.executeUpdate();
                    }

                    // Commit all database changes
                    connection.commit();

                } catch (Exception e) {

                    connection.rollback();
                    throw e;

                } finally {

                    connection.setAutoCommit(true);
                }
            }

            // Update session after successful database commit
            session.setAttribute("quizScore", score);
            session.setAttribute("quizIncorrect", incorrect);
            session.setAttribute("quizUnanswered", unanswered);
            session.setAttribute("totalQuestions", total);
            session.setAttribute("quizSubmitted", true);

            response.sendRedirect(
                    request.getContextPath() + "/quiz-result.jsp");

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to save quiz result.", e);
        }
    }
}