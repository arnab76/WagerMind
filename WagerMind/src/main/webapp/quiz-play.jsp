<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.google.gson.*"%>
<%@ page import="com.wagermind.model.User"%>

<%
User loggedInUser = (User) session.getAttribute("loggedInUser");

if (loggedInUser == null) {
    response.sendRedirect("login.jsp");
    return;
}

String generatedQuiz = (String) session.getAttribute("generatedQuiz");

if (generatedQuiz == null || generatedQuiz.isEmpty()) {
    response.sendRedirect("dashboard");
    return;
}

JsonObject quiz = JsonParser.parseString(generatedQuiz).getAsJsonObject();
JsonArray questions = quiz.getAsJsonArray("questions");

String category = (String) session.getAttribute("quizCategory");
String difficulty = (String) session.getAttribute("quizDifficulty");
Integer timer = (Integer) session.getAttribute("quizTimer");

if (questions == null || timer == null || questions.isEmpty() || timer <= 0) {
    response.sendRedirect("dashboard");
    return;
}
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">
    <title>WagerMind — Take Quiz</title>

    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">

    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/quiz-play.css">
</head>

<body class="page-play">

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<nav class="topbar" aria-label="Quiz">
    <a class="brand" href="dashboard">
        <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
        <span class="brand-word">Wager<b>Mind</b></span>
    </a>

    <div class="topbar-actions">
        <span class="topbar-chip">
            <svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg>
            <%= difficulty %>
        </span>
        <a class="btn btn-ghost btn-sm" href="dashboard">Exit quiz</a>
    </div>
</nav>

<main class="play-page" id="main">

    <!-- HEADER -->
    <header class="play-head">
        <div class="play-title">
            <span class="eyebrow">
                <svg class="icon" aria-hidden="true"><use href="#i-compass"/></svg>
                <%= category %>
            </span>

            <h1><%= category %> quiz</h1>
            <p>Pick the answer you trust most, then move on before the timer runs out.</p>

            <div class="play-meta">
                <span>
                    <svg class="icon" aria-hidden="true"><use href="#i-layers"/></svg>
                    <%= questions.size() %> questions
                </span>
                <span>
                    <svg class="icon" aria-hidden="true"><use href="#i-timer"/></svg>
                    <%= timer %>s per question
                </span>
                <span>
                    <svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg>
                    <%= difficulty %> mode
                </span>
            </div>
        </div>

        <div class="timer-card" id="timer-card">
            <span class="timer-label">
                <svg class="icon" aria-hidden="true"><use href="#i-timer"/></svg>
                Time left
            </span>
            <h2 id="timer">00:00</h2>
            <div class="timer-track"><i id="timer-fill"></i></div>
        </div>
    </header>

    <!-- PROGRESS -->
    <div class="progress-card">
        <div class="progress-details">
            <h3 id="question-number">Question 1</h3>
            <span id="progress-text">0% completed</span>
        </div>
        <div class="progress-container">
            <div class="progress-bar" id="progress-bar"></div>
        </div>
    </div>

    <!-- QUESTIONS -->
    <form id="quiz-form" action="submit-quiz" method="post">

        <%
        for (int i = 0; i < questions.size(); i++) {
            JsonObject question = questions.get(i).getAsJsonObject();
            JsonObject options = question.getAsJsonObject("options");
        %>

        <section class="question-card"
            style="<%= i == 0 ? "" : "display:none;" %>">

            <div class="question-top">
                <p class="question-label">
                    <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
                    Question <%= i + 1 %> of <%= questions.size() %>
                </p>
                <span class="question-hint">Press A &ndash; D to answer</span>
            </div>

            <h2><%= question.get("question").getAsString() %></h2>

            <div class="answer-options">

                <%
                for (String option : new String[]{"A", "B", "C", "D"}) {
                %>

                <label class="answer-option">
                    <input type="radio"
                        name="answer_<%= i %>"
                        value="<%= option %>">

                    <span class="option-letter"><%= option %></span>

                    <span class="option-text">
                        <%= options.get(option).getAsString() %>
                    </span>

                    <span class="option-check" aria-hidden="true">
                        <svg class="icon"><use href="#i-check"/></svg>
                    </span>
                </label>

                <%
                }
                %>

            </div>
        </section>

        <%
        }
        %>

        <div class="question-navigation">

            <button type="button" class="btn btn-ghost" id="prev-btn"
                onclick="prevQuestion()" style="display:none;">
                <svg class="icon" aria-hidden="true"><use href="#i-arrow-left"/></svg>
                Previous
            </button>

            <button type="button" class="btn btn-primary" id="next-btn"
                onclick="nextQuestion()">
                Next question
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </button>

            <button type="submit" class="btn btn-accent" id="submit-btn"
                style="display:none;">
                Submit quiz
                <svg class="icon" aria-hidden="true"><use href="#i-check"/></svg>
            </button>

        </div>

    </form>

</main>

<script>
    const questionCards = document.querySelectorAll(".question-card");
    const totalQuestions = questionCards.length;

    let currentQuestion = 0;
    let timeLeft = 0;
    let countdown = null;
    let quizSubmitted = false;

    const questionTime = Number("<%= timer %>");

    const nextBtn = document.getElementById("next-btn");
    const prevBtn = document.getElementById("prev-btn");
    const submitBtn = document.getElementById("submit-btn");
    const questionNumber = document.getElementById("question-number");
    const progressBar = document.getElementById("progress-bar");
    const progressText = document.getElementById("progress-text");
    const timerDisplay = document.getElementById("timer");
    const timerCard = document.getElementById("timer-card");
    const timerFill = document.getElementById("timer-fill");
    const quizForm = document.getElementById("quiz-form");

    function updateTimer() {

        const minutes = Math.floor(timeLeft / 60);
        const seconds = timeLeft % 60;

        timerDisplay.textContent =
            String(minutes).padStart(2, "0") + ":" +
            String(seconds).padStart(2, "0");

        const remaining = Math.max(0, Math.min(100,
            (timeLeft / questionTime) * 100));

        timerFill.style.width = remaining + "%";

        timerCard.classList.toggle("timer-warning", timeLeft <= 5);

        if (timeLeft <= 0) {

            clearInterval(countdown);

            if (currentQuestion < totalQuestions - 1) {
                showQuestion(currentQuestion + 1);
            } else {
                submitQuiz();
            }

            return;
        }

        timeLeft--;
    }

    function startTimer() {

        clearInterval(countdown);

        timeLeft = questionTime;

        timerFill.style.width = "100%";
        timerCard.classList.remove("timer-warning");

        updateTimer();

        countdown = setInterval(updateTimer, 1000);
    }

    function showQuestion(index) {

        if (index < 0 || index >= totalQuestions || quizSubmitted) {
            return;
        }

        questionCards.forEach((card, i) => {
            card.style.display = i === index ? "block" : "none";
        });

        currentQuestion = index;

        questionNumber.textContent =
            "Question " + (index + 1) + " of " + totalQuestions;

        nextBtn.style.display =
            index === totalQuestions - 1 ? "none" : "inline-flex";

        prevBtn.style.display =
            index === 0 ? "none" : "inline-flex";

        submitBtn.style.display =
            index === totalQuestions - 1 ? "inline-flex" : "none";

        const progress = ((index + 1) / totalQuestions) * 100;

        progressBar.style.width = progress + "%";
        progressText.textContent = Math.round(progress) + "% completed";

        startTimer();
    }

    function nextQuestion() {

        if (currentQuestion < totalQuestions - 1) {
            showQuestion(currentQuestion + 1);
        }
    }

    function prevQuestion() {

        if (currentQuestion > 0) {
            showQuestion(currentQuestion - 1);
        }
    }

    function submitQuiz() {

        if (quizSubmitted) {
            return;
        }

        quizSubmitted = true;

        clearInterval(countdown);

        quizForm.querySelectorAll("input[required]").forEach(input => {
            input.required = false;
        });

        quizForm.submit();
    }

    /* Keyboard shortcuts: A-D selects an answer, arrows move between questions */
    document.addEventListener("keydown", function (event) {

        if (quizSubmitted || event.target.matches("button")) {
            return;
        }

        const key = event.key.toUpperCase();
        const card = questionCards[currentQuestion];

        if (["A", "B", "C", "D"].includes(key)) {

            const option = card.querySelector(
                'input[value="' + key + '"]');

            if (option) {
                option.checked = true;
                event.preventDefault();
            }
        }

        if (event.key === "ArrowRight") {
            nextQuestion();
        }

        if (event.key === "ArrowLeft") {
            prevQuestion();
        }
    });

    quizForm.addEventListener("submit", function (event) {

        event.preventDefault();

        submitQuiz();
    });

    showQuestion(0);
</script>

</body>
</html>
