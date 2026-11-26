package com.wagermind.util;

public final class Constants {

    private Constants() {
        // Prevent object creation.
    }

    // Application information
    public static final String APP_NAME = "WagerMind";

    // Session attributes
    public static final String SESSION_USER = "loggedInUser";
    public static final String SESSION_USER_ID = "userId";
    public static final String SESSION_USERNAME = "username";
    public static final String SESSION_ROLE = "userRole";

    // User roles
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    // User status
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_BLOCKED = "BLOCKED";
    public static final String STATUS_INACTIVE = "INACTIVE";

    // Quiz difficulty
    public static final String DIFFICULTY_EASY = "EASY";
    public static final String DIFFICULTY_MEDIUM = "MEDIUM";
    public static final String DIFFICULTY_HARD = "HARD";

    // Quiz modes
    public static final String MODE_DOCUMENT = "DOCUMENT";
    public static final String MODE_CATEGORY = "CATEGORY";
    public static final String MODE_PRACTICE = "PRACTICE";
    public static final String MODE_LEVEL = "LEVEL";

    // Question types
    public static final String QUESTION_MCQ = "MCQ";
    public static final String QUESTION_MULTIPLE_RESPONSE =
            "MULTIPLE_RESPONSE";
    public static final String QUESTION_TRUE_FALSE = "TRUE_FALSE";
    public static final String QUESTION_FILL_BLANK = "FILL_BLANK";
    public static final String QUESTION_MATCHING = "MATCHING";
    public static final String QUESTION_ORDERING = "ORDERING";
    public static final String QUESTION_HOTSPOT = "HOTSPOT";
    public static final String QUESTION_NUMERICAL = "NUMERICAL";

    // Document processing status
    public static final String DOCUMENT_PENDING = "PENDING";
    public static final String DOCUMENT_PROCESSING = "PROCESSING";
    public static final String DOCUMENT_COMPLETED = "COMPLETED";
    public static final String DOCUMENT_FAILED = "FAILED";

    // Question review status
    public static final String REVIEW_PENDING = "PENDING";
    public static final String REVIEW_APPROVED = "APPROVED";
    public static final String REVIEW_REJECTED = "REJECTED";

    // Quiz attempt status
    public static final String ATTEMPT_IN_PROGRESS = "IN_PROGRESS";
    public static final String ATTEMPT_COMPLETED = "COMPLETED";
    public static final String ATTEMPT_ABANDONED = "ABANDONED";

    // Application messages
    public static final String ERROR_GENERAL =
            "Something went wrong. Please try again.";

    public static final String ERROR_LOGIN =
            "Invalid username/email or password.";

    public static final String ERROR_UNAUTHORIZED =
            "You are not authorized to access this page.";

    public static final String SUCCESS_REGISTER =
            "Registration successful. Please log in.";

    // Default pagination
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;

    // Upload configuration
    public static final long MAX_UPLOAD_SIZE =
            10L * 1024L * 1024L; // 10 MB

    // AI configuration
    public static final String OLLAMA_BASE_URL =
            "http://localhost:11434";

    public static final String OLLAMA_DEFAULT_MODEL =
            "llama3.2:1b";

    public static final int AI_TIMEOUT_SECONDS = 120;
}