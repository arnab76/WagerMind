<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">
    <meta name="description"
          content="WagerMind turns any topic into a fast, colourful AI-powered quiz. Pick a category, beat the clock and grow your streak.">
    <title>WagerMind — Playful AI Quizzes</title>
    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/navbar.css">
    <link rel="stylesheet" href="css/landing.css">
</head>
<body class="page-marketing">

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<nav class="navbar" aria-label="Main">
    <a class="brand" href="index.jsp">
        <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
        <span class="brand-word">Wager<b>Mind</b></span>
    </a>

    <div class="nav-links">
        <a href="#categories">Categories</a>
        <a href="#features">Features</a>
        <a href="#how">How it works</a>
    </div>

    <div class="nav-actions">
        <a class="btn btn-ghost btn-sm" href="login.jsp">Log in</a>
        <a class="btn btn-primary btn-sm" href="register.jsp">
            Get started
            <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
        </a>
    </div>
</nav>

<main id="main">

    <!-- ================= HERO ================= -->
    <section class="hero">
        <div class="hero-copy">
            <span class="eyebrow">
                <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
                AI powered quiz arena
            </span>

            <h1>
                Challenge your mind.
                <span class="grad-text">Collect the wins.</span>
            </h1>

            <p class="hero-lede">
                Six categories, endless questions. WagerMind builds a fresh
                AI quiz every round so you can test your knowledge, beat the
                timer and watch your streak grow.
            </p>

            <div class="hero-actions">
                <a class="btn btn-primary btn-lg" href="register.jsp">
                    Start playing free
                    <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
                </a>
                <a class="btn btn-ghost btn-lg" href="login.jsp">
                    <svg class="icon" aria-hidden="true"><use href="#i-play"/></svg>
                    Continue a session
                </a>
            </div>

            <ul class="hero-stats">
                <li>
                    <strong>6</strong>
                    <span>Quiz categories</span>
                </li>
                <li>
                    <strong>AI</strong>
                    <span>Fresh questions</span>
                </li>
                <li>
                    <strong>5&ndash;20</strong>
                    <span>Questions per round</span>
                </li>
            </ul>
        </div>

        <div class="hero-art" aria-hidden="true">
            <div class="mock-card">
                <div class="mock-head">
                    <span class="mock-dots"><i></i><i></i><i></i></span>
                    <span class="mock-chip">Science &middot; Medium</span>
                </div>

                <p class="mock-question">
                    Which planet is known as the Red Planet?
                </p>

                <div class="mock-answers">
                    <div class="mock-answer">
                        <span class="letter">A</span> Venus
                    </div>
                    <div class="mock-answer correct">
                        <span class="letter">B</span> Mars
                        <svg class="icon" aria-hidden="true"><use href="#i-check"/></svg>
                    </div>
                    <div class="mock-answer">
                        <span class="letter">C</span> Jupiter
                    </div>
                    <div class="mock-answer">
                        <span class="letter">D</span> Saturn
                    </div>
                </div>

                <div class="mock-foot">
                    <span class="mock-timer">
                        <svg class="icon" aria-hidden="true"><use href="#i-timer"/></svg>
                        00:12
                    </span>
                    <span class="mock-progress"><i></i></span>
                    <span class="mock-xp">+240 XP</span>
                </div>
            </div>

            <span class="float-chip ft-a">
                <svg class="icon" aria-hidden="true"><use href="#i-fire"/></svg>
                7 day streak
            </span>
            <span class="float-chip ft-b">
                <svg class="icon" aria-hidden="true"><use href="#i-trophy"/></svg>
                Personal best
            </span>
            <span class="float-chip ft-c">
                <svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg>
                Instant results
            </span>
        </div>
    </section>

    <!-- ================= CATEGORY STRIP ================= -->
    <section class="cat-strip" id="categories">
        <h2 class="sr-only">Quiz categories</h2>
        <ul class="cat-strip-list">
            <li class="cat-pill c-blue">
                <span class="cat-dot"><svg class="icon" aria-hidden="true"><use href="#i-globe"/></svg></span>
                General Knowledge
            </li>
            <li class="cat-pill c-orange">
                <span class="cat-dot"><svg class="icon" aria-hidden="true"><use href="#i-activity"/></svg></span>
                Sports
            </li>
            <li class="cat-pill c-violet">
                <span class="cat-dot"><svg class="icon" aria-hidden="true"><use href="#i-code"/></svg></span>
                Technology
            </li>
            <li class="cat-pill c-green">
                <span class="cat-dot"><svg class="icon" aria-hidden="true"><use href="#i-flask"/></svg></span>
                Science
            </li>
            <li class="cat-pill c-yellow">
                <span class="cat-dot"><svg class="icon" aria-hidden="true"><use href="#i-book"/></svg></span>
                History
            </li>
            <li class="cat-pill c-rose">
                <span class="cat-dot"><svg class="icon" aria-hidden="true"><use href="#i-calculator"/></svg></span>
                Mathematics
            </li>
        </ul>
    </section>

    <!-- ================= FEATURES ================= -->
    <section class="features" id="features">
        <div class="section-head">
            <span class="eyebrow">
                <svg class="icon" aria-hidden="true"><use href="#i-layers"/></svg>
                Why WagerMind
            </span>
            <h2>Built for people who love a good challenge</h2>
            <p>
                Everything you need to turn five spare minutes into a proper
                brain workout.
            </p>
        </div>

        <div class="feature-grid">
            <article class="feature-card f-violet">
                <span class="icon-tile">
                    <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
                </span>
                <h3>AI generated quizzes</h3>
                <p>
                    Questions are written on the fly, so no two rounds feel the
                    same and the answers never get stale.
                </p>
            </article>

            <article class="feature-card f-orange">
                <span class="icon-tile">
                    <svg class="icon" aria-hidden="true"><use href="#i-timer"/></svg>
                </span>
                <h3>Beat the clock</h3>
                <p>
                    Choose 15 to 60 seconds per question. Fast answers keep the
                    pressure on and the energy high.
                </p>
            </article>

            <article class="feature-card f-green">
                <span class="icon-tile">
                    <svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg>
                </span>
                <h3>Every score tracked</h3>
                <p>
                    Streaks, averages and points live on your dashboard, plus a
                    full history of every round you play.
                </p>
            </article>
        </div>
    </section>

    <!-- ================= HOW IT WORKS ================= -->
    <section class="steps" id="how">
        <div class="section-head">
            <span class="eyebrow">
                <svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg>
                Three quick steps
            </span>
            <h2>From topic to score in under a minute</h2>
        </div>

        <ol class="step-grid">
            <li class="step-card">
                <span class="step-num">01</span>
                <h3>Pick your category</h3>
                <p>General Knowledge, Sports, Technology, Science, History or Mathematics.</p>
            </li>
            <li class="step-card">
                <span class="step-num">02</span>
                <h3>Set the challenge</h3>
                <p>Dial in the difficulty, question count and timer, then let the AI build the quiz.</p>
            </li>
            <li class="step-card">
                <span class="step-num">03</span>
                <h3>Play and improve</h3>
                <p>Answer under pressure, then review your score, streak and history.</p>
            </li>
        </ol>
    </section>

    <!-- ================= CTA ================= -->
    <section class="cta-band">
        <div class="cta-copy">
            <h2>Your next streak starts today</h2>
            <p>Create a free account and jump into your first AI quiz in seconds.</p>
        </div>
        <div class="cta-actions">
            <a class="btn btn-white btn-lg" href="register.jsp">
                Create free account
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </a>
            <a class="btn btn-outline-light btn-lg" href="login.jsp">Log in</a>
        </div>
    </section>

</main>

<footer class="footer">
    <div class="footer-inner">
        <a class="brand" href="index.jsp">
            <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
            <span class="brand-word">Wager<b>Mind</b></span>
        </a>
        <p>&copy; 2026 WagerMind. All rights reserved.</p>
        <div class="footer-links">
            <a href="#categories">Categories</a>
            <a href="#features">Features</a>
            <a href="register.jsp">Get started</a>
        </div>
    </div>
</footer>

</body>
</html>
