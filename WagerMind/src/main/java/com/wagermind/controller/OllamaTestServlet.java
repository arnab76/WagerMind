package com.wagermind.controller;

import java.io.IOException;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wagermind.service.OllamaService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ollama-test")
public class OllamaTestServlet extends HttpServlet {

    private final OllamaService ollamaService = new OllamaService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        try {
            String prompt =
                    "Generate one multiple-choice general knowledge question "
                    + "with four options and identify the correct answer.";

            String result = ollamaService.generateResponse(prompt);

            JsonObject json = JsonParser.parseString(result)
                    .getAsJsonObject();

            String generatedText = json.get("response").getAsString();

            response.getWriter().println(
                    "WAGERMIND AI CONNECTION SUCCESSFUL!\n\n"
                    + generatedText
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("AI request was interrupted.");

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println(
                    "AI CONNECTION FAILED: " + e.getMessage()
            );
        }
    }
}