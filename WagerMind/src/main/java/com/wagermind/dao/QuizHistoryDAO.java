package com.wagermind.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.wagermind.model.QuizHistory;
import com.wagermind.util.DBConnection;

public class QuizHistoryDAO {

    public List<QuizHistory> getQuizHistory(int userId)
            throws SQLException {

        List<QuizHistory> history = new ArrayList<>();

        String sql = """
            SELECT
                q.quiz_id,
                q.title,
                q.quiz_mode,
                q.difficulty,
                qa.score,
                qa.max_score,
                qr.percentage,
                qr.correct_count,
                qr.wrong_count,
                qr.unanswered_count,
                qr.completed_at
            FROM quiz_results qr
            JOIN quiz_attempts qa
                ON qr.attempt_id = qa.attempt_id
            JOIN quizzes q
                ON qa.quiz_id = q.quiz_id
            WHERE qr.user_id = ?
            ORDER BY qr.completed_at DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    QuizHistory item = new QuizHistory();

                    item.setQuizId(rs.getLong("quiz_id"));
                    item.setTitle(rs.getString("title"));
                    item.setQuizMode(rs.getString("quiz_mode"));
                    item.setDifficulty(rs.getString("difficulty"));
                    item.setScore(rs.getDouble("score"));
                    item.setMaxScore(rs.getDouble("max_score"));
                    item.setPercentage(rs.getDouble("percentage"));
                    item.setCorrectCount(rs.getInt("correct_count"));
                    item.setWrongCount(rs.getInt("wrong_count"));
                    item.setUnansweredCount(
                        rs.getInt("unanswered_count")
                    );
                    item.setCompletedAt(
                        rs.getTimestamp("completed_at")
                    );

                    history.add(item);
                }
            }
        }

        return history;
    }
}