package com.wagermind.agent;

import com.wagermind.model.Question;

import java.util.List;

public class QuizGenerationAgent {

    private final QuestionPromptBuilder promptBuilder;
    private final OllamaClient ollamaClient;
    private final AIQuestionParser questionParser;

    public QuizGenerationAgent() {
        this.promptBuilder = new QuestionPromptBuilder();
        this.ollamaClient = new OllamaClient();
        this.questionParser = new AIQuestionParser();
    }

    public QuizGenerationAgent(
            QuestionPromptBuilder promptBuilder,
            OllamaClient ollamaClient,
            AIQuestionParser questionParser) {

        if (promptBuilder == null
                || ollamaClient == null
                || questionParser == null) {
            throw new IllegalArgumentException(
                    "Agent dependencies cannot be null."
            );
        }

        this.promptBuilder = promptBuilder;
        this.ollamaClient = ollamaClient;
        this.questionParser = questionParser;
    }

    /**
     * Generates quiz questions from uploaded document text.
     */
    public List<Question> generateFromDocument(
            String documentText,
            String difficulty,
            int questionCount) {

        String prompt = promptBuilder.buildDocumentPrompt(
                documentText,
                difficulty,
                questionCount
        );

        return generateQuestions(prompt, questionCount);
    }

    /**
     * Generates quiz questions from a selected topic.
     */
    public List<Question> generateFromTopic(
            String topic,
            String description,
            String difficulty,
            int questionCount) {

        String prompt = promptBuilder.buildTopicPrompt(
                topic,
                description,
                difficulty,
                questionCount
        );

        return generateQuestions(prompt, questionCount);
    }

    /**
     * Sends the prompt to Ollama and parses the response.
     */
    private List<Question> generateQuestions(
            String prompt,
            int expectedQuestionCount) {

        String aiResponse = ollamaClient.generate(prompt);

        List<Question> questions =
                questionParser.parseQuestions(aiResponse);

        if (questions.size() != expectedQuestionCount) {
            throw new IllegalStateException(
                    "Expected " + expectedQuestionCount
                    + " questions, but AI generated "
                    + questions.size() + ". Please generate again."
            );
        }

        return questions;
    }
}