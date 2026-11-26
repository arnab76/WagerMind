-- =====================================================
-- WAGERMIND DATABASE SCHEMA
-- Database: wagermind
-- PostgreSQL
-- =====================================================

-- Run separately before executing this script:
-- CREATE DATABASE wagermind;

-- Connect to wagermind before executing the remaining SQL.

-- This script reproduces the schema used by the application.
-- Every statement is written to be safe to run on a fresh database.

BEGIN;

-- =====================================================
-- 1. USERS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
        CHECK (role IN ('USER', 'ADMIN')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'BLOCKED', 'INACTIVE')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- 2. DOCUMENTS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS documents (
    document_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_path VARCHAR(500) NOT NULL,
    mime_type VARCHAR(100),
    extracted_text TEXT,
    processing_status VARCHAR(30) NOT NULL DEFAULT 'PENDING'
        CHECK (
            processing_status IN (
                'PENDING',
                'PROCESSING',
                'COMPLETED',
                'FAILED'
            )
        ),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_documents_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 3. CATEGORIES TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS categories (
    category_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_name VARCHAR(150) NOT NULL UNIQUE,
    description TEXT,
    status BOOLEAN NOT NULL DEFAULT TRUE
);

-- =====================================================
-- 4. TOPICS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS topics (
    topic_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_id BIGINT NOT NULL,
    topic_name VARCHAR(150) NOT NULL,
    description TEXT,

    CONSTRAINT unique_topic
        UNIQUE (category_id, topic_name),

    CONSTRAINT fk_topics_category
        FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 5. QUIZZES TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS quizzes (
    quiz_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    document_id BIGINT,
    category_id BIGINT,
    topic_id BIGINT,

    title VARCHAR(255) NOT NULL,

    quiz_mode VARCHAR(30) NOT NULL
        CHECK (
            quiz_mode IN (
                'DOCUMENT',
                'CATEGORY',
                'PRACTICE',
                'LEVEL'
            )
        ),

    difficulty VARCHAR(20) NOT NULL DEFAULT 'MEDIUM'
        CHECK (
            difficulty IN ('EASY', 'MEDIUM', 'HARD')
        ),

    question_count INTEGER NOT NULL
        CHECK (question_count > 0),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_quizzes_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_quizzes_document
        FOREIGN KEY (document_id)
        REFERENCES documents(document_id)
        ON DELETE SET NULL,

    CONSTRAINT fk_quizzes_category
        FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
        ON DELETE SET NULL,

    CONSTRAINT fk_quizzes_topic
        FOREIGN KEY (topic_id)
        REFERENCES topics(topic_id)
        ON DELETE SET NULL
);

-- =====================================================
-- 6. QUESTIONS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS questions (
    question_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quiz_id BIGINT NOT NULL,

    question_type VARCHAR(40) NOT NULL
        CHECK (
            question_type IN (
                'MCQ',
                'MULTIPLE_RESPONSE',
                'TRUE_FALSE',
                'FILL_BLANK',
                'MATCHING',
                'ORDERING',
                'HOTSPOT',
                'NUMERICAL'
            )
        ),

    question_text TEXT NOT NULL,

    options_json JSONB,
    answer_json JSONB NOT NULL,
    explanation TEXT,

    difficulty VARCHAR(20) DEFAULT 'MEDIUM'
        CHECK (
            difficulty IN ('EASY', 'MEDIUM', 'HARD')
        ),

    marks NUMERIC(8, 2) NOT NULL DEFAULT 10,
    negative_marks NUMERIC(8, 2) NOT NULL DEFAULT 0,

    review_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (
            review_status IN ('PENDING', 'APPROVED', 'REJECTED')
        ),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_question_marks
        CHECK (marks >= 0 AND negative_marks >= 0),

    CONSTRAINT fk_questions_quiz
        FOREIGN KEY (quiz_id)
        REFERENCES quizzes(quiz_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 7. QUIZ ATTEMPTS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS quiz_attempts (
    attempt_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quiz_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP,

    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
        CHECK (
            status IN ('IN_PROGRESS', 'COMPLETED', 'ABANDONED')
        ),

    score NUMERIC(10, 2) NOT NULL DEFAULT 0,
    max_score NUMERIC(10, 2) NOT NULL DEFAULT 0,
    accuracy NUMERIC(5, 2) NOT NULL DEFAULT 0,

    CONSTRAINT check_attempt_score
        CHECK (
            max_score >= 0
            AND accuracy >= 0
            AND accuracy <= 100
        ),

    CONSTRAINT fk_attempts_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_attempts_quiz
        FOREIGN KEY (quiz_id)
        REFERENCES quizzes(quiz_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 8. ATTEMPT ANSWERS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS attempt_answers (
    answer_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,

    user_answer_json JSONB,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    marks_awarded NUMERIC(8, 2) NOT NULL DEFAULT 0,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_attempt_question
        UNIQUE (attempt_id, question_id),

    CONSTRAINT fk_answers_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempts(attempt_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_answers_question
        FOREIGN KEY (question_id)
        REFERENCES questions(question_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 9. QUIZ RESULTS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS quiz_results (
    result_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    attempt_id BIGINT NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,

    score NUMERIC(10, 2) NOT NULL DEFAULT 0,
    percentage NUMERIC(5, 2) NOT NULL DEFAULT 0,

    correct_count INTEGER NOT NULL DEFAULT 0,
    wrong_count INTEGER NOT NULL DEFAULT 0,
    unanswered_count INTEGER NOT NULL DEFAULT 0,

    completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_result_counts
        CHECK (
            correct_count >= 0
            AND wrong_count >= 0
            AND unanswered_count >= 0
        ),

    CONSTRAINT check_result_percentage
        CHECK (percentage >= 0 AND percentage <= 100),

    CONSTRAINT fk_results_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempts(attempt_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_results_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 10. PLAYER LEVELS TABLE
-- =====================================================

CREATE TABLE IF NOT EXISTS player_levels (
    player_level_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,

    current_level INTEGER NOT NULL DEFAULT 1
        CHECK (current_level >= 1),

    experience_points INTEGER NOT NULL DEFAULT 0
        CHECK (experience_points >= 0),

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_levels_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 11. LEADERBOARD VIEW
-- =====================================================

CREATE OR REPLACE VIEW leaderboard AS
SELECT
    u.user_id,
    u.username,
    COUNT(r.result_id) AS total_quizzes,
    COALESCE(AVG(r.percentage), 0) AS average_accuracy,
    COALESCE(SUM(r.score), 0) AS total_score
FROM users u
LEFT JOIN quiz_results r
    ON r.user_id = u.user_id
WHERE u.status = 'ACTIVE'
  AND u.role = 'USER'
GROUP BY u.user_id, u.username;

-- =====================================================
-- 12. INDEXES
-- =====================================================

CREATE INDEX IF NOT EXISTS idx_documents_user
    ON documents(user_id);

CREATE INDEX IF NOT EXISTS idx_quizzes_user
    ON quizzes(user_id);

CREATE INDEX IF NOT EXISTS idx_quizzes_category
    ON quizzes(category_id);

CREATE INDEX IF NOT EXISTS idx_questions_quiz
    ON questions(quiz_id);

CREATE INDEX IF NOT EXISTS idx_attempts_user
    ON quiz_attempts(user_id);

CREATE INDEX IF NOT EXISTS idx_attempts_quiz
    ON quiz_attempts(quiz_id);

CREATE INDEX IF NOT EXISTS idx_answers_attempt
    ON attempt_answers(attempt_id);

CREATE INDEX IF NOT EXISTS idx_results_user
    ON quiz_results(user_id);

CREATE INDEX IF NOT EXISTS idx_levels_user
    ON player_levels(user_id);

COMMIT;
