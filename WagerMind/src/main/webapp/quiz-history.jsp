<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="com.wagermind.model.QuizHistory" %>
<%@ page import="com.wagermind.model.User" %>

<%
    User loggedInUser = (User) session.getAttribute("loggedInUser");

    if (loggedInUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<QuizHistory> history =
        (List<QuizHistory>) request.getAttribute("quizHistory");

    SimpleDateFormat dateFormat =
        new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    int attempts = history == null ? 0 : history.size();

    double totalPct = 0;
    double bestPct = 0;

    if (history != null) {
        for (QuizHistory entry : history) {
            double p = entry.getPercentage();
            totalPct += p;
            if (p > bestPct) {
                bestPct = p;
            }
        }
    }

    double avgPct = attempts > 0 ? totalPct / attempts : 0;
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">

    <title>Quiz history — WagerMind</title>

    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">

    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/quiz-history.css">
</head>

<body class="page-history">

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<nav class="topbar" aria-label="Main">
    <a class="brand" href="dashboard">
        <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
        <span class="brand-word">Wager<b>Mind</b></span>
    </a>

    <div class="topbar-actions">
        <a class="btn btn-ghost btn-sm" href="dashboard">
            <svg class="icon" aria-hidden="true"><use href="#i-arrow-left"/></svg>
            Dashboard
        </a>
    </div>
</nav>

<main class="history-page" id="main">

    <header class="history-head">
        <div class="history-head-copy">
            <span class="eyebrow">
                <svg class="icon" aria-hidden="true"><use href="#i-clock"/></svg>
                Your archive
            </span>

            <h1>Quiz history</h1>

            <p>
                Every round you have finished, newest first. Use it to spot the
                topics where you are strongest.
            </p>
        </div>

        <div class="history-summary">
            <div class="summary-chip">
                <span class="summary-ic s-violet">
                    <svg class="icon" aria-hidden="true"><use href="#i-layers"/></svg>
                </span>
                <span>
                    <small>Attempts</small>
                    <strong><%= attempts %></strong>
                </span>
            </div>

            <div class="summary-chip">
                <span class="summary-ic s-blue">
                    <svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg>
                </span>
                <span>
                    <small>Average</small>
                    <strong><%= String.format("%.0f", avgPct) %>%</strong>
                </span>
            </div>

            <div class="summary-chip">
                <span class="summary-ic s-green">
                    <svg class="icon" aria-hidden="true"><use href="#i-trophy"/></svg>
                </span>
                <span>
                    <small>Best</small>
                    <strong><%= String.format("%.0f", bestPct) %>%</strong>
                </span>
            </div>
        </div>
    </header>

    <% if (history == null || history.isEmpty()) { %>

        <section class="empty-history">
            <span class="empty-ic">
                <svg class="icon" aria-hidden="true"><use href="#i-layers"/></svg>
            </span>
            <h2>No quiz history yet</h2>
            <p>Complete your first quiz and your scores will land here.</p>
            <a href="quiz.jsp" class="btn btn-primary btn-lg">
                Start a quiz
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </a>
        </section>

    <% } else { %>

        <section class="history-table-wrapper">

            <table class="history-table">
                <caption class="sr-only">
                    Your completed quiz attempts with score, percentage and date
                </caption>

                <thead>
                    <tr>
                        <th scope="col">Quiz</th>
                        <th scope="col">Mode</th>
                        <th scope="col">Difficulty</th>
                        <th scope="col">Score</th>
                        <th scope="col">Percentage</th>
                        <th scope="col">Correct</th>
                        <th scope="col">Wrong</th>
                        <th scope="col">Date</th>
                    </tr>
                </thead>

                <tbody>
                <% for (QuizHistory item : history) {

                    double pct = item.getPercentage();

                    String pctClass = pct >= 80
                        ? "pct-high"
                        : (pct >= 50 ? "pct-mid" : "pct-low");
                %>
                    <tr>
                        <td data-label="Quiz">
                            <%= item.getTitle() == null ? "Untitled quiz" : item.getTitle() %>
                        </td>

                        <td data-label="Mode">
                            <span class="table-chip"><%= item.getQuizMode() %></span>
                        </td>

                        <td data-label="Difficulty">
                            <span class="table-chip"><%= item.getDifficulty() %></span>
                        </td>

                        <td data-label="Score">
                            <%= String.format("%.0f / %.0f",
                                item.getScore(),
                                item.getMaxScore()) %>
                        </td>

                        <td data-label="Percentage">
                            <strong class="pct <%= pctClass %>">
                                <%= String.format("%.1f%%", pct) %>
                            </strong>
                        </td>

                        <td data-label="Correct"><%= item.getCorrectCount() %></td>

                        <td data-label="Wrong"><%= item.getWrongCount() %></td>

                        <td data-label="Date">
                            <%= item.getCompletedAt() != null
                                ? dateFormat.format(item.getCompletedAt())
                                : "N/A" %>
                        </td>
                    </tr>
                <% } %>
                </tbody>
            </table>

        </section>

    <% } %>

</main>

</body>
</html>
