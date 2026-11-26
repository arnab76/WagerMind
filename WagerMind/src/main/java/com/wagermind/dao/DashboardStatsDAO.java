package com.wagermind.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.wagermind.model.DashboardStats;
import com.wagermind.util.DBConnection;

public class DashboardStatsDAO {

    public DashboardStats getDashboardStats(int userId)
            throws SQLException {

        DashboardStats stats = new DashboardStats();

        String sql = """
            SELECT
                COUNT(*) AS quizzes_completed,
                COALESCE(AVG(percentage), 0) AS average_score,
                COALESCE(SUM(score), 0) AS total_points
            FROM quiz_results
            WHERE user_id = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    stats.setQuizzesCompleted(
                        rs.getInt("quizzes_completed")
                    );

                    stats.setAverageScore(
                        rs.getDouble("average_score")
                    );

                    stats.setTotalPoints(
                        rs.getDouble("total_points")
                    );
                }
            }
        }

        // Streak will be calculated in the next step.
        stats.setCurrentStreak(0);

        return stats;
    }
}