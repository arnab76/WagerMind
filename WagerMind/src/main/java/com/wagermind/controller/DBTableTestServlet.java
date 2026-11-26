package com.wagermind.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import com.wagermind.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/db-table-test")
public class DBTableTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        String sql = "SELECT table_name FROM information_schema.tables "
                   + "WHERE table_schema = 'public' ORDER BY table_name";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            response.getWriter().println("WAGER MIND DATABASE TABLES");
            response.getWriter().println("--------------------------");

            while (resultSet.next()) {
                response.getWriter().println(resultSet.getString("table_name"));
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("TABLE TEST FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}