<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.wagermind.model.User" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Locale" %>
<%
    User user = (User) session.getAttribute("loggedInUser");

    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String username = user.getUsername() == null || user.getUsername().isEmpty()
            ? "Player"
            : user.getUsername();

    String initial = username.substring(0, 1).toUpperCase(Locale.ROOT);
    String email = user.getEmail() == null ? "—" : user.getEmail();
    String role = user.getRole() == null || user.getRole().isEmpty()
            ? "Player"
            : user.getRole();
    String status = user.getStatus() == null || user.getStatus().isEmpty()
            ? "Active"
            : user.getStatus();

    SimpleDateFormat memberFormat = new SimpleDateFormat("dd MMMM yyyy");
    String memberSince = user.getCreatedAt() != null
            ? memberFormat.format(user.getCreatedAt())
            : "—";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">

    <title>My profile — WagerMind</title>

    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">

    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/profile.css">
</head>

<body class="page-profile">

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

<main class="profile-page" id="main">

    <header class="profile-head">
        <span class="eyebrow">
            <svg class="icon" aria-hidden="true"><use href="#i-user"/></svg>
            Your account
        </span>
        <h1>My profile</h1>
        <p>The details tied to your quizzes, streaks and scores.</p>
    </header>

    <div class="profile-grid">

        <!-- IDENTITY CARD -->
        <section class="identity-card" aria-labelledby="identity-title">

            <div class="identity-banner" aria-hidden="true">
                <span class="bubble b1"></span>
                <span class="bubble b2"></span>
                <span class="bubble b3"></span>
            </div>

            <div class="identity-body">

                <div class="identity-avatar"><%= initial %></div>

                <h2 id="identity-title"><%= username %></h2>

                <p class="identity-mail">
                    <svg class="icon" aria-hidden="true"><use href="#i-mail"/></svg>
                    <%= email %>
                </p>

                <div class="identity-tags">
                    <span class="tag tag-violet">
                        <svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg>
                        <%= role %>
                    </span>
                    <span class="tag tag-green">
                        <span class="status-dot" aria-hidden="true"></span>
                        <%= status %>
                    </span>
                </div>

                <dl class="identity-facts">
                    <div>
                        <dt>Member since</dt>
                        <dd><%= memberSince %></dd>
                    </div>
                    <div>
                        <dt>Player ID</dt>
                        <dd>#<%= user.getUserId() %></dd>
                    </div>
                    <div>
                        <dt>Email</dt>
                        <dd class="fact-mail"><%= email %></dd>
                    </div>
                </dl>

            </div>
        </section>

        <!-- SIDE COLUMN -->
        <div class="profile-side">

            <section class="quick-card" aria-labelledby="quick-title">
                <h2 id="quick-title">Jump back in</h2>

                <div class="quick-list">

                    <a class="quick-link q-violet" href="quiz.jsp">
                        <span class="quick-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg>
                        </span>
                        <span class="quick-text">
                            <strong>Start a new quiz</strong>
                            <small>Pick a category and go</small>
                        </span>
                        <svg class="icon quick-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>

                    <a class="quick-link q-blue" href="quiz-history">
                        <span class="quick-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-clock"/></svg>
                        </span>
                        <span class="quick-text">
                            <strong>Quiz history</strong>
                            <small>Review every finished round</small>
                        </span>
                        <svg class="icon quick-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>

                    <a class="quick-link q-green" href="dashboard#performance">
                        <span class="quick-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg>
                        </span>
                        <span class="quick-text">
                            <strong>My performance</strong>
                            <small>Scores, streaks and points</small>
                        </span>
                        <svg class="icon quick-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>

                </div>
            </section>

            <section class="tip-card" aria-labelledby="tip-title">
                <span class="tip-ic">
                    <svg class="icon" aria-hidden="true"><use href="#i-info"/></svg>
                </span>
                <div>
                    <h2 id="tip-title">Account settings</h2>
                    <p>
                        Username and email changes are handled on the account
                        service. Everything else — quizzes, scores and streaks —
                        updates automatically as you play.
                    </p>
                </div>
            </section>

            <a class="logout-card" href="logout">
                <span class="logout-ic">
                    <svg class="icon" aria-hidden="true"><use href="#i-logout"/></svg>
                </span>
                <span>
                    <strong>Log out of WagerMind</strong>
                    <small>You can always jump back in.</small>
                </span>
            </a>

        </div>

    </div>

</main>

</body>
</html>
