<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.wagermind.model.User" %>
<%@ page import="com.wagermind.model.QuizHistory" %>
<%@ page import="com.wagermind.model.DashboardStats" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    User user = (User) session.getAttribute("loggedInUser");

    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String username = user.getUsername() == null || user.getUsername().isEmpty()
            ? "Player"
            : user.getUsername();

    String initial = username.substring(0, 1).toUpperCase(java.util.Locale.ROOT);

    // Get quiz history
    List<QuizHistory> quizHistory =
        (List<QuizHistory>) request.getAttribute("quizHistory");

    // Get dashboard statistics
    DashboardStats stats =
        (DashboardStats) request.getAttribute("dashboardStats");

    int completed = stats != null
        ? stats.getQuizzesCompleted() : 0;

    double average = stats != null
        ? stats.getAverageScore() : 0;

    int streak = stats != null
        ? stats.getCurrentStreak() : 0;

    double points = stats != null
        ? stats.getTotalPoints() : 0;

    int averageRounded = (int) Math.round(Math.max(0, Math.min(100, average)));

    SimpleDateFormat dateFormat =
        new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
        content="width=device-width, initial-scale=1.0">

    <meta name="theme-color" content="#6c4bf4">

    <title>WagerMind — Dashboard</title>

    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">

    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/dashboard.css">

</head>

<body class="page-dashboard">

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<div class="dashboard-layout">

    <!-- ============================================================
         SIDEBAR
         ============================================================ -->
    <aside class="sidebar">

        <a class="brand sidebar-brand" href="dashboard">
            <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
            <span class="brand-word">Wager<b>Mind</b></span>
        </a>

        <nav class="side-nav" aria-label="Dashboard sections">

            <a href="dashboard" class="active" aria-current="page">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-grid"/></svg></span>
                Dashboard
            </a>

            <a href="quiz.jsp">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-compass"/></svg></span>
                Explore quizzes
            </a>

            <a href="#performance">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg></span>
                My performance
            </a>

            <a href="#activity">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-clock"/></svg></span>
                Recent activity
            </a>

            <a href="profile.jsp">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-user"/></svg></span>
                My profile
            </a>

        </nav>

        <div class="side-promo">
            <span class="side-promo-ic"><svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg></span>
            <p>Feeling sharp? A fresh AI quiz is waiting.</p>
            <a class="btn btn-white btn-sm btn-block" href="quiz.jsp">Play now</a>
        </div>

        <div class="sidebar-bottom">

            <a href="index.jsp">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-home"/></svg></span>
                Home
            </a>

            <a href="logout">
                <span class="side-ic"><svg class="icon" aria-hidden="true"><use href="#i-logout"/></svg></span>
                Log out
            </a>

        </div>

    </aside>


    <!-- ============================================================
         MAIN CONTENT
         ============================================================ -->
    <main class="dashboard-main" id="main">

        <!-- TOP BAR -->
        <header class="dash-head">

            <div class="dash-greeting">
                <p class="dash-kicker">
                    <svg class="icon" aria-hidden="true"><use href="#i-calendar"/></svg>
                    Your learning hub
                </p>
                <h2>Ready for a quiz, <%= username %>?</h2>
            </div>

            <div class="dash-head-right">

                <a class="points-pill" href="#performance">
                    <span class="points-ic"><svg class="icon" aria-hidden="true"><use href="#i-gem"/></svg></span>
                    <span class="points-text">
                        <small>Total points</small>
                        <strong><%= String.format("%.0f", points) %></strong>
                    </span>
                </a>

                <a class="user-pill" href="profile.jsp">
                    <span class="avatar"><%= initial %></span>
                    <span class="user-meta">
                        <b><%= username %></b>
                        <small>View profile</small>
                    </span>
                </a>

            </div>

        </header>


        <!-- WELCOME BANNER -->
        <section class="welcome-banner" aria-labelledby="welcome-title">

            <div class="banner-copy">

                <span class="eyebrow on-dark">
                    <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
                    AI powered quiz arena
                </span>

                <h1 id="welcome-title">
                    Hello, <%= username %>!
                </h1>

                <p>
                    Six categories, fresh AI questions and a timer that keeps you
                    honest. Pick a topic and get your next score on the board.
                </p>

                <div class="banner-actions">
                    <a class="btn btn-white" href="quiz.jsp">
                        Start a quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                    <a class="btn btn-outline-light" href="quiz-history">
                        Quiz history
                    </a>
                </div>

            </div>

            <div class="banner-art" aria-hidden="true">

                <div class="banner-ring" style="--p: <%= averageRounded %>">
                    <div class="banner-ring-inner">
                        <strong><%= averageRounded %><small>%</small></strong>
                        <span>avg score</span>
                    </div>
                </div>

                <span class="banner-chip chip-streak">
                    <svg class="icon"><use href="#i-fire"/></svg>
                    <%= streak %> day streak
                </span>

                <span class="banner-chip chip-done">
                    <svg class="icon"><use href="#i-target"/></svg>
                    <%= completed %> completed
                </span>

            </div>

        </section>


        <!-- STATISTICS -->
        <section class="stats-grid" id="performance" aria-label="Your statistics">

            <article class="stat-card">
                <span class="stat-icon">
                    <svg class="icon" aria-hidden="true"><use href="#i-target"/></svg>
                </span>
                <div class="stat-body">
                    <h3><%= completed %></h3>
                    <p>Quizzes completed</p>
                </div>
                <span class="stat-trend">all time</span>
            </article>

            <article class="stat-card">
                <span class="stat-icon">
                    <svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg>
                </span>
                <div class="stat-body">
                    <h3><%= String.format("%.1f", average) %><small>%</small></h3>
                    <p>Average score</p>
                </div>
                <span class="stat-trend">per round</span>
            </article>

            <article class="stat-card">
                <span class="stat-icon">
                    <svg class="icon" aria-hidden="true"><use href="#i-fire"/></svg>
                </span>
                <div class="stat-body">
                    <h3><%= streak %><small> d</small></h3>
                    <p>Current streak</p>
                </div>
                <span class="stat-trend">keep going</span>
            </article>

            <article class="stat-card">
                <span class="stat-icon">
                    <svg class="icon" aria-hidden="true"><use href="#i-star"/></svg>
                </span>
                <div class="stat-body">
                    <h3><%= String.format("%.0f", points) %></h3>
                    <p>Total points</p>
                </div>
                <span class="stat-trend">earned</span>
            </article>

        </section>


        <!-- QUIZ CATEGORIES -->
        <section class="dashboard-section" id="categories">

            <div class="section-heading">

                <div class="section-title">
                    <span class="section-ic"><svg class="icon" aria-hidden="true"><use href="#i-compass"/></svg></span>
                    <div>
                        <h2>Explore quiz categories</h2>
                        <p>Choose a topic and test your knowledge.</p>
                    </div>
                </div>

                <a class="btn btn-ghost btn-sm" href="quiz.jsp">
                    Build a quiz
                    <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                </a>

            </div>


            <div class="category-grid">

                <article class="category-card cat-blue">
                    <span class="category-icon">
                        <svg class="icon" aria-hidden="true"><use href="#i-globe"/></svg>
                    </span>
                    <h3>General Knowledge</h3>
                    <p>Challenge yourself with questions about the world.</p>
                    <a href="quiz.jsp?category=General%20Knowledge">
                        Explore quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                </article>

                <article class="category-card cat-orange">
                    <span class="category-icon">
                        <svg class="icon" aria-hidden="true"><use href="#i-activity"/></svg>
                    </span>
                    <h3>Sports</h3>
                    <p>Test your knowledge of sports and competitions.</p>
                    <a href="quiz.jsp?category=Sports">
                        Explore quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                </article>

                <article class="category-card cat-violet">
                    <span class="category-icon">
                        <svg class="icon" aria-hidden="true"><use href="#i-code"/></svg>
                    </span>
                    <h3>Technology</h3>
                    <p>Explore computers, AI and modern technology.</p>
                    <a href="quiz.jsp?category=Technology">
                        Explore quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                </article>

                <article class="category-card cat-green">
                    <span class="category-icon">
                        <svg class="icon" aria-hidden="true"><use href="#i-flask"/></svg>
                    </span>
                    <h3>Science</h3>
                    <p>Discover fascinating science and breakthroughs.</p>
                    <a href="quiz.jsp?category=Science">
                        Explore quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                </article>

                <article class="category-card cat-yellow">
                    <span class="category-icon">
                        <svg class="icon" aria-hidden="true"><use href="#i-book"/></svg>
                    </span>
                    <h3>History</h3>
                    <p>Travel through historical events and civilizations.</p>
                    <a href="quiz.jsp?category=History">
                        Explore quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                </article>

                <article class="category-card cat-rose">
                    <span class="category-icon">
                        <svg class="icon" aria-hidden="true"><use href="#i-calculator"/></svg>
                    </span>
                    <h3>Mathematics</h3>
                    <p>Improve your logical and mathematical skills.</p>
                    <a href="quiz.jsp?category=Mathematics">
                        Explore quiz
                        <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                    </a>
                </article>

            </div>

        </section>


        <!-- RECENT ACTIVITY -->
        <section class="dashboard-section" id="activity">

            <div class="section-heading">

                <div class="section-title">
                    <span class="section-ic"><svg class="icon" aria-hidden="true"><use href="#i-clock"/></svg></span>
                    <div>
                        <h2>Recent quiz activity</h2>
                        <p>Your latest attempts, newest first.</p>
                    </div>
                </div>

                <a class="btn btn-ghost btn-sm" href="quiz-history">
                    View all
                    <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                </a>

            </div>


            <div class="activity-list">

                <% if (quizHistory != null && !quizHistory.isEmpty()) {

                    int count = 0;

                    for (QuizHistory item : quizHistory) {

                        if (count++ >= 5) {
                            break;
                        }

                        String title = item.getTitle() == null
                            ? "Untitled Quiz"
                            : item.getTitle();

                        title = title.replace("&", "&amp;")
                                     .replace("<", "&lt;")
                                     .replace(">", "&gt;")
                                     .replace("\"", "&quot;")
                                     .replace("'", "&#39;");

                        double pct = item.getPercentage();

                        String pctClass = pct >= 80
                            ? "score-high"
                            : (pct >= 50 ? "score-mid" : "score-low");
                %>

                    <article class="activity-card">

                        <span class="activity-icon">
                            <svg class="icon" aria-hidden="true"><use href="#i-layers"/></svg>
                        </span>

                        <div class="activity-body">
                            <h3><%= title %></h3>
                            <p>
                                <span class="meta-chip"><%= item.getDifficulty() %></span>
                                <span class="meta-dot" aria-hidden="true">&middot;</span>
                                <%= item.getCompletedAt() != null
                                    ? dateFormat.format(item.getCompletedAt())
                                    : "Date unavailable" %>
                            </p>
                        </div>

                        <span class="score-pill <%= pctClass %>">
                            <%= String.format("%.0f", pct) %>%
                        </span>

                    </article>

                <%
                    }

                } else {
                %>

                    <div class="empty-activity">
                        <span class="empty-ic">
                            <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
                        </span>
                        <div>
                            <h3>No quizzes completed yet</h3>
                            <p>Play your first round and your activity will show up right here.</p>
                        </div>
                        <a class="btn btn-primary btn-sm" href="quiz.jsp">Start a quiz</a>
                    </div>

                <% } %>

            </div>

        </section>


        <!-- FOOTER -->
        <footer class="dashboard-footer">
            &copy; 2026 WagerMind. All rights reserved.
        </footer>

    </main>

</div>

</body>

</html>
