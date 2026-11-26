<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.wagermind.model.User" %>

<%
    User loggedInUser = (User) session.getAttribute("loggedInUser");

    if (loggedInUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    Integer score = (Integer) session.getAttribute("quizScore");
    Integer total = (Integer) session.getAttribute("totalQuestions");
    Integer storedIncorrect = (Integer) session.getAttribute("quizIncorrect");

    if (score == null || total == null || total <= 0) {
        response.sendRedirect("dashboard");
        return;
    }

    double percentage = (score * 100.0) / total;
    int incorrect = storedIncorrect != null
            ? storedIncorrect
            : total - score;

    int ringPercent = (int) Math.round(Math.max(0, Math.min(100, percentage)));

    String performanceMessage;
    String performanceTitle;
    String perfClass;

    if (percentage >= 80) {
        performanceTitle = "Excellent work!";
        performanceMessage = "Outstanding round. Your timing and accuracy were both on point.";
        perfClass = "perf-high";
    } else if (percentage >= 50) {
        performanceTitle = "Good effort!";
        performanceMessage = "Solid progress. A little more practice and the next round is yours.";
        perfClass = "perf-mid";
    } else {
        performanceTitle = "Keep learning!";
        performanceMessage = "Every attempt sharpens you up. Jump back in and try another topic.";
        perfClass = "perf-low";
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">

    <title>WagerMind — Quiz Results</title>

    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">

    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/quiz-result.css">
</head>

<body class="page-result">

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<nav class="topbar" aria-label="Results">
    <a class="brand" href="dashboard">
        <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
        <span class="brand-word">Wager<b>Mind</b></span>
    </a>

    <div class="topbar-actions">
        <a class="btn btn-ghost btn-sm" href="dashboard">
            <svg class="icon" aria-hidden="true"><use href="#i-grid"/></svg>
            Dashboard
        </a>
    </div>
</nav>

<main class="result-page" id="main">

    <section class="result-card <%= perfClass %>">

        <div class="confetti" aria-hidden="true">
            <i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i>
        </div>

        <div class="result-top">

            <div class="score-ring" style="--p: <%= ringPercent %>">
                <div class="score-ring-inner">
                    <strong><%= String.format("%.1f", percentage) %><small>%</small></strong>
                    <span>final score</span>
                </div>
            </div>

            <div class="result-copy">
                <span class="perf-badge">
                    <svg class="icon" aria-hidden="true"><use href="#i-trophy"/></svg>
                    <%= performanceTitle %>
                </span>

                <h1>Quiz complete!</h1>

                <p class="result-subtitle">
                    <%= performanceMessage %>
                </p>

                <p class="score-fraction">
                    <strong><%= score %></strong> of <strong><%= total %></strong> correct answers
                </p>
            </div>

        </div>

        <!-- STATISTICS -->
        <div class="result-stats">

            <div class="stat-box correct">
                <span class="stat-ic">
                    <svg class="icon" aria-hidden="true"><use href="#i-check"/></svg>
                </span>
                <span class="stat-number"><%= score %></span>
                <span class="stat-label">Correct</span>
            </div>

            <div class="stat-box incorrect">
                <span class="stat-ic">
                    <svg class="icon" aria-hidden="true"><use href="#i-x"/></svg>
                </span>
                <span class="stat-number"><%= incorrect %></span>
                <span class="stat-label">Incorrect</span>
            </div>

            <div class="stat-box total">
                <span class="stat-ic">
                    <svg class="icon" aria-hidden="true"><use href="#i-layers"/></svg>
                </span>
                <span class="stat-number"><%= total %></span>
                <span class="stat-label">Total</span>
            </div>

        </div>

        <!-- ACTIONS -->
        <div class="result-actions">
            <a href="quiz.jsp" class="btn btn-primary btn-lg">
                Take another quiz
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </a>

            <a href="dashboard" class="btn btn-ghost btn-lg">
                Back to dashboard
            </a>
        </div>

    </section>

</main>

</body>
</html>
