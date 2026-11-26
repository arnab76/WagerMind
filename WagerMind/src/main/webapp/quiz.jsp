<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.wagermind.model.User" %>
<%
    User user = (User) session.getAttribute("loggedInUser");

    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String category = request.getParameter("category");

    if (category == null) {
        category = "General Knowledge";
    }

    String[] categories = {
        "General Knowledge", "Sports", "Technology",
        "Science", "History", "Mathematics"
    };

    boolean validCategory = false;

    for (String item : categories) {
        if (item.equals(category)) {
            validCategory = true;
            break;
        }
    }

    if (!validCategory) {
        category = "General Knowledge";
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">

    <title>Build a quiz — WagerMind</title>

    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">

    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/quiz.css">
</head>

<body class="page-config">

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<nav class="topbar" aria-label="Main">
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

<main class="config-page" id="main">

    <header class="config-head">
        <span class="eyebrow">
            <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
            AI quiz builder
        </span>

        <h1>Customise your challenge</h1>

        <p>
            Pick a topic, set the difficulty and choose how hard the clock
            should push you. The AI writes the rest.
        </p>
    </header>

    <form action="start-quiz" method="post" class="config-card">

        <!-- 1. CATEGORY -->
        <section class="config-section">
            <div class="config-label">
                <span class="step-badge">1</span>
                <div>
                    <h2>Choose a category</h2>
                    <p>Six topics, each with its own flavour.</p>
                </div>
            </div>

            <div class="field">
                <label class="sr-only" for="category">Category</label>
                <select id="category" name="category" required>
                    <% for (String item : categories) { %>
                        <option value="<%= item %>"
                            <%= item.equals(category) ? "selected" : "" %>>
                            <%= item %>
                        </option>
                    <% } %>
                </select>
            </div>
        </section>

        <!-- 2. DIFFICULTY -->
        <section class="config-section">
            <div class="config-label">
                <span class="step-badge">2</span>
                <div>
                    <h2>Set the difficulty</h2>
                    <p>Questions get sharper as the level climbs.</p>
                </div>
            </div>

            <div class="difficulty-options">

                <label class="difficulty-card easy">
                    <input type="radio" name="difficulty" value="Easy" checked>
                    <span class="diff-top">
                        <span class="diff-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-leaf"/></svg>
                        </span>
                        <span class="diff-name">Easy</span>
                        <span class="diff-mark" aria-hidden="true">
                            <svg class="icon"><use href="#i-check"/></svg>
                        </span>
                    </span>
                    <small>Beginner friendly</small>
                </label>

                <label class="difficulty-card medium">
                    <input type="radio" name="difficulty" value="Medium">
                    <span class="diff-top">
                        <span class="diff-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg>
                        </span>
                        <span class="diff-name">Medium</span>
                        <span class="diff-mark" aria-hidden="true">
                            <svg class="icon"><use href="#i-check"/></svg>
                        </span>
                    </span>
                    <small>A solid stretch</small>
                </label>

                <label class="difficulty-card hard">
                    <input type="radio" name="difficulty" value="Hard">
                    <span class="diff-top">
                        <span class="diff-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-fire"/></svg>
                        </span>
                        <span class="diff-name">Hard</span>
                        <span class="diff-mark" aria-hidden="true">
                            <svg class="icon"><use href="#i-check"/></svg>
                        </span>
                    </span>
                    <small>Expert territory</small>
                </label>

            </div>
        </section>

        <!-- 3. LENGTH + TIMER -->
        <section class="config-section config-split">

            <div class="split-item">
                <div class="config-label">
                    <span class="step-badge">3</span>
                    <div>
                        <h2>Questions</h2>
                        <p>How long is the round?</p>
                    </div>
                </div>

                <div class="field">
                    <label class="sr-only" for="questionCount">Number of questions</label>
                    <select id="questionCount" name="questionCount" required>
                        <option value="5">5 questions</option>
                        <option value="10" selected>10 questions</option>
                        <option value="15">15 questions</option>
                        <option value="20">20 questions</option>
                    </select>
                </div>
            </div>

            <div class="split-item">
                <div class="config-label">
                    <span class="step-badge">4</span>
                    <div>
                        <h2>Time per question</h2>
                        <p>Beat the clock, every question.</p>
                    </div>
                </div>

                <div class="field">
                    <label class="sr-only" for="timer">Time per question</label>
                    <select id="timer" name="timer" required>
                        <option value="15">15 seconds</option>
                        <option value="30" selected>30 seconds</option>
                        <option value="45">45 seconds</option>
                        <option value="60">60 seconds</option>
                    </select>
                </div>
            </div>

        </section>

        <!-- ACTIONS -->
        <div class="config-actions">
            <button type="submit" class="btn btn-primary btn-lg btn-block">
                Generate AI quiz
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </button>

            <p class="config-hint">
                <svg class="icon" aria-hidden="true"><use href="#i-info"/></svg>
                Questions are generated on the spot, so give it a moment.
            </p>

            <a href="dashboard" class="back-link">
                <svg class="icon" aria-hidden="true"><use href="#i-arrow-left"/></svg>
                Back to dashboard
            </a>
        </div>

    </form>

</main>

</body>
</html>
