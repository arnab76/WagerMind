package com.wagermind.agent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wagermind.model.Question;
import com.wagermind.util.JsonUtil;
import com.wagermind.util.Constants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AIQuestionParser {

    private static final List<String> SUPPORTED_TYPES = Arrays.asList(
            Constants.QUESTION_MCQ,
            Constants.QUESTION_MULTIPLE_RESPONSE,
            Constants.QUESTION_TRUE_FALSE,
            Constants.QUESTION_FILL_BLANK,
            Constants.QUESTION_MATCHING,
            Constants.QUESTION_ORDERING,
            Constants.QUESTION_HOTSPOT,
            Constants.QUESTION_NUMERICAL
    );

    /**
     * Parses Ollama's JSON response into Question objects.
     */
    public List<Question> parseQuestions(String aiResponse) {

        if (aiResponse == null || aiResponse.isBlank()) {
            throw new IllegalArgumentException(
                    "AI response cannot be empty."
            );
        }

        try {
            JsonElement rootElement =
                    JsonParser.parseString(aiResponse.trim());

            if (!rootElement.isJsonObject()) {
                throw new IllegalArgumentException(
                        "AI response must be a JSON object."
                );
            }

            JsonObject root = rootElement.getAsJsonObject();

            if (!root.has("questions")
                    || !root.get("questions").isJsonArray()) {
                throw new IllegalArgumentException(
                        "AI response does not contain a questions array."
                );
            }

            JsonArray questionArray = root.getAsJsonArray("questions");

            List<Question> questions = new ArrayList<>();

            for (JsonElement element : questionArray) {

                if (!element.isJsonObject()) {
                    throw new IllegalArgumentException(
                            "Invalid question object in AI response."
                    );
                }

                Question question = parseQuestion(
                        element.getAsJsonObject()
                );

                questions.add(question);
            }

            if (questions.isEmpty()) {
                throw new IllegalArgumentException(
                        "AI did not generate any questions."
                );
            }

            return questions;

        } catch (IllegalStateException e) {

            throw new IllegalArgumentException(
                    "Invalid question JSON structure.",
                    e
            );

        } catch (com.google.gson.JsonParseException e) {

            throw new IllegalArgumentException(
                    "AI returned invalid JSON.",
                    e
            );
        }
    }

    /**
     * Converts one JSON question into a Question model.
     */
    private Question parseQuestion(JsonObject json) {

        String questionText = getRequiredString(
                json,
                "questionText"
        );

        String questionType = getRequiredString(
                json,
                "questionType"
        ).toUpperCase();

        if (!SUPPORTED_TYPES.contains(questionType)) {
            throw new IllegalArgumentException(
                    "Unsupported question type: " + questionType
            );
        }

        if (!json.has("correctAnswer")
                || json.get("correctAnswer").isJsonNull()) {
            throw new IllegalArgumentException(
                    "Question is missing correctAnswer."
            );
        }

        JsonElement optionsElement = json.has("options")
                ? json.get("options")
                : null;

        JsonElement correctAnswerElement =
                json.get("correctAnswer");

        String options = optionsElement == null
                || optionsElement.isJsonNull()
                ? "[]"
                : JsonUtil.toJson(optionsElement);

        String correctAnswer =
                JsonUtil.toJson(correctAnswerElement);

        String explanation = json.has("explanation")
                && !json.get("explanation").isJsonNull()
                ? json.get("explanation").getAsString()
                : "";

        BigDecimal marks;

        try {
            marks = json.has("marks")
                    ? json.get("marks").getAsBigDecimal()
                    : BigDecimal.ONE;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Invalid marks value.",
                    e
            );
        }

        if (marks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Question marks must be greater than zero."
            );
        }

        Question question = new Question();

        question.setQuestionText(questionText);
        question.setQuestionType(questionType);
        question.setOptions(options);
        question.setCorrectAnswer(correctAnswer);
        question.setExplanation(explanation);
        question.setMarks(marks.intValue());
        question.setReviewStatus(Constants.REVIEW_PENDING);

        return question;
    }

    /**
     * Reads a required non-empty JSON string.
     */
    private String getRequiredString(
            JsonObject json,
            String fieldName) {

        if (!json.has(fieldName)
                || json.get(fieldName).isJsonNull()) {

            throw new IllegalArgumentException(
                    "Missing required field: " + fieldName
            );
        }

        String value = json.get(fieldName).getAsString().trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }

        return value;
    }
}