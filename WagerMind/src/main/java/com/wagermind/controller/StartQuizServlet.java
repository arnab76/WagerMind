package com.wagermind.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wagermind.model.User;
import com.wagermind.service.OllamaService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/start-quiz")
public class StartQuizServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int MAX_RETRIES = 3;

    private final OllamaService ollamaService = new OllamaService();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect("login.jsp");
            return;
        }

        String category = request.getParameter("category");
        String difficulty = request.getParameter("difficulty");
        String questionCount = request.getParameter("questionCount");
        String timer = request.getParameter("timer");

        try {

            int count = Integer.parseInt(questionCount);
            int seconds = Integer.parseInt(timer);

            if (!isValidCategory(category)
                    || !isValidDifficulty(difficulty)
                    || !isValidCount(count)
                    || !isValidTimer(seconds)) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid quiz configuration.");

                return;
            }

            JsonArray questions = new JsonArray();

            for (int i = 1; i <= count; i++) {

                System.out.println(
                        "Generating question " + i + " of " + count);

                JsonObject question = generateValidQuestion(
                        category,
                        difficulty,
                        questions,
                        i
                );

                questions.add(question);

                System.out.println(
                        "Accepted question " + i + ": " + question);
            }

            if (questions.size() != count) {
                throw new Exception(
                        "Could not generate all requested questions.");
            }

            JsonObject quizJson = new JsonObject();
            quizJson.add("questions", questions);

            session.removeAttribute("quizSubmitted");
            session.removeAttribute("quizScore");
            session.removeAttribute("quizIncorrect");
            session.removeAttribute("quizUnanswered");
            session.removeAttribute("totalQuestions");

            session.setAttribute("quizCategory", category);
            session.setAttribute("quizDifficulty", difficulty);
            session.setAttribute("quizQuestionCount", count);
            session.setAttribute("quizTimer", seconds);
            session.setAttribute("generatedQuiz", quizJson.toString());

            System.out.println(
                    "FINAL GENERATED QUIZ: " + quizJson);

            response.sendRedirect("quiz-play.jsp");

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "AI generation was interrupted.");

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Quiz generation failed: " + e.getMessage());
        }
    }

    private JsonObject generateValidQuestion(
            String category,
            String difficulty,
            JsonArray existingQuestions,
            int questionNumber)
            throws Exception {

        Exception lastError = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {

            try {

                String topic = getSubtopic(
                        category,
                        questionNumber,
                        attempt
                );

                StringBuilder prompt = new StringBuilder();

                prompt.append(
                        "Create exactly ONE original multiple-choice quiz question. ");

                prompt.append("Category: ")
                        .append(category)
                        .append(". ");

                prompt.append("Difficulty: ")
                        .append(difficulty)
                        .append(". ");

                prompt.append("Required subject: ")
                        .append(topic)
                        .append(". ");

                prompt.append(
                        "The question MUST be about the required subject. ");

                prompt.append(
                        "Choose a different fact and concept from all previous questions. ");

                prompt.append(
                        "Do not ask about planets unless the required subject is astronomy. ");

                prompt.append(
                        "Use a clear factual question with one definitely correct answer. ");

                prompt.append(
                        "Return exactly these three fields: question, options, answer. ");

                prompt.append(
                        "Options must contain exactly four different non-empty strings: A, B, C, D. ");

                prompt.append(
                        "Answer must be exactly one letter: A, B, C, or D. ");

                prompt.append(
                        "Do not add extra fields, explanations, or markdown. ");

                prompt.append(
                        "Use this exact JSON structure: ");

                prompt.append(
                        "{\"question\":\"Sample question?\","
                        + "\"options\":{\"A\":\"First\","
                        + "\"B\":\"Second\","
                        + "\"C\":\"Third\","
                        + "\"D\":\"Fourth\"},"
                        + "\"answer\":\"A\"}. ");

                if (existingQuestions.size() > 0) {

                    prompt.append(
                            "FORBIDDEN PREVIOUS QUESTIONS: ");

                    for (JsonElement element : existingQuestions) {

                        String previousQuestion = element
                                .getAsJsonObject()
                                .get("question")
                                .getAsString();

                        prompt.append("[")
                                .append(previousQuestion)
                                .append("] ");
                    }

                    prompt.append(
                            "Never repeat or rephrase any forbidden question. ");
                }

                prompt.append(
                        "Return only one complete valid JSON object.");

                System.out.println(
                        "Question " + questionNumber
                        + " - Attempt " + attempt
                        + " of " + MAX_RETRIES);

                System.out.println("Assigned topic: " + topic);

                String result =
                        ollamaService.generateResponse(prompt.toString());

                JsonObject outerJson =
                        JsonParser.parseString(result).getAsJsonObject();

                if (!outerJson.has("response")
                        || outerJson.get("response").isJsonNull()) {

                    throw new Exception(
                            "Ollama response field is missing.");
                }

                String generatedText =
                        outerJson.get("response").getAsString().trim();

                System.out.println(
                        "Generated response: " + generatedText);

                JsonElement questionElement =
                        JsonParser.parseString(generatedText);

                if (!questionElement.isJsonObject()) {

                    throw new Exception(
                            "AI did not return a JSON object.");
                }

                JsonObject question =
                        questionElement.getAsJsonObject();

                validateQuestion(question, questionNumber);

                if (isDuplicateQuestion(question, existingQuestions)) {

                    throw new Exception(
                            "AI generated a duplicate question.");
                }

                return question;

            } catch (InterruptedException e) {

                throw e;

            } catch (Exception e) {

                lastError = e;

                System.err.println(
                        "Question " + questionNumber
                        + " failed on attempt " + attempt
                        + ": " + e.getMessage());
            }
        }

        throw new Exception(
                "Could not generate a valid unique question "
                + questionNumber + " after "
                + MAX_RETRIES + " attempts. Last error: "
                + (lastError != null
                        ? lastError.getMessage()
                        : "Unknown error."),
                lastError
        );
    }

    // Assign a different subject to each question and retry.
    private String getSubtopic(
            String category,
            int questionNumber,
            int attempt) {

        String[] topics;

        switch (category) {

            case "General Knowledge":

                topics = new String[]{
                    "World Geography",
                    "Animals and Wildlife",
                    "Ancient Civilizations",
                    "Famous Books and Literature",
                    "Human Body",
                    "World Landmarks",
                    "Inventions and Discoveries",
                    "Languages and Culture",
                    "Food and Traditions",
                    "Famous Personalities",
                    "Space and Astronomy",
                    "World Records"
                };

                break;

            case "Sports":

                topics = new String[]{
                    "Cricket",
                    "Football",
                    "Olympic Games",
                    "Tennis",
                    "Badminton",
                    "Basketball",
                    "Sports Rules",
                    "Famous Athletes",
                    "Sports History",
                    "Sports Equipment",
                    "World Championships",
                    "Sports Records"
                };

                break;

            case "Technology":

                topics = new String[]{
                    "Programming Languages",
                    "Computer Hardware",
                    "Internet and Web",
                    "Artificial Intelligence",
                    "Cybersecurity",
                    "Database Systems",
                    "Operating Systems",
                    "Computer Networks",
                    "Mobile Technology",
                    "Software Development",
                    "Cloud Computing",
                    "Technology History"
                };

                break;

            case "Science":

                topics = new String[]{
                    "Biology",
                    "Chemistry",
                    "Physics",
                    "Astronomy",
                    "Human Anatomy",
                    "Animals and Plants",
                    "Earth Science",
                    "Scientific Discoveries",
                    "Genetics",
                    "Energy and Electricity",
                    "Environmental Science",
                    "Scientific Instruments"
                };

                break;

            case "History":

                topics = new String[]{
                    "Ancient Egypt",
                    "Ancient India",
                    "Ancient Greece and Rome",
                    "World War History",
                    "Indian Independence",
                    "Famous Historical Leaders",
                    "Medieval History",
                    "Historical Inventions",
                    "World Civilizations",
                    "Historical Monuments",
                    "European History",
                    "Modern World History"
                };

                break;

            case "Mathematics":

                topics = new String[]{
                    "Arithmetic",
                    "Algebra",
                    "Geometry",
                    "Fractions and Decimals",
                    "Number Theory",
                    "Percentages",
                    "Statistics",
                    "Probability",
                    "Measurement",
                    "Basic Trigonometry",
                    "Mathematical Patterns",
                    "Logical Mathematics"
                };

                break;

            default:

                topics = new String[]{
                    "General Knowledge",
                    "World Geography",
                    "Science",
                    "History"
                };
        }

        int index = Math.floorMod(
                questionNumber + attempt - 2,
                topics.length
        );

        return topics[index];
    }

    private void validateQuestion(JsonObject question, int number)
            throws Exception {

        if (!question.has("question")
                || !question.get("question").isJsonPrimitive()
                || !question.get("question").getAsJsonPrimitive().isString()
                || !question.has("options")
                || !question.get("options").isJsonObject()
                || !question.has("answer")
                || !question.get("answer").isJsonPrimitive()
                || !question.get("answer").getAsJsonPrimitive().isString()) {

            throw new Exception(
                    "Invalid question structure at position " + number);
        }

        String questionText =
                question.get("question").getAsString().trim();

        if (questionText.isEmpty()) {

            throw new Exception(
                    "Empty question at position " + number);
        }

        JsonObject options =
                question.getAsJsonObject("options");

        if (options.size() != 4) {

            throw new Exception(
                    "Question " + number
                    + " must have exactly four options.");
        }

        Set<String> uniqueOptions = new HashSet<>();

        for (String option : new String[]{"A", "B", "C", "D"}) {

            if (!options.has(option)
                    || options.get(option).isJsonNull()
                    || !options.get(option).isJsonPrimitive()
                    || !options.get(option).getAsJsonPrimitive().isString()) {

                throw new Exception(
                        "Invalid option " + option
                        + " in question " + number);
            }

            String optionText =
                    options.get(option).getAsString().trim();

            if (optionText.isEmpty()
                    || !uniqueOptions.add(
                            optionText.toLowerCase(Locale.ROOT))) {

                throw new Exception(
                        "Duplicate or empty option in question "
                        + number);
            }
        }

        String answer =
                question.get("answer").getAsString().trim();

        if (!Arrays.asList("A", "B", "C", "D").contains(answer)) {

            throw new Exception(
                    "Invalid answer in question " + number);
        }
    }

    private boolean isDuplicateQuestion(
            JsonObject question,
            JsonArray existingQuestions) {

        String newQuestion = normalizeQuestion(
                question.get("question").getAsString());

        for (JsonElement element : existingQuestions) {

            String existingQuestion = normalizeQuestion(
                    element.getAsJsonObject()
                            .get("question")
                            .getAsString());

            if (newQuestion.equals(existingQuestion)) {
                return true;
            }
        }

        return false;
    }

    private String normalizeQuestion(String question) {

        return question.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    private boolean isValidCategory(String category) {

        return category != null
                && Arrays.asList(
                        "General Knowledge",
                        "Sports",
                        "Technology",
                        "Science",
                        "History",
                        "Mathematics")
                        .contains(category);
    }

    private boolean isValidDifficulty(String difficulty) {

        return "Easy".equals(difficulty)
                || "Medium".equals(difficulty)
                || "Hard".equals(difficulty);
    }

    private boolean isValidCount(int count) {

        return count == 5 || count == 10
                || count == 15 || count == 20;
    }

    private boolean isValidTimer(int seconds) {

        return seconds == 15 || seconds == 30
                || seconds == 45 || seconds == 60;
    }
}