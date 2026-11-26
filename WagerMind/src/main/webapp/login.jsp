<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">
    <title>Log in — WagerMind</title>
    <link rel="icon"
          href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Crect width='32' height='32' rx='9' fill='%236c4bf4'/%3E%3Cpath d='M18 6 10 18h5l-1 8 8-12h-5z' fill='%23ffd166'/%3E%3C/svg%3E">
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/navbar.css">
</head>
<body>

<%@ include file="/WEB-INF/jspf/icons.jspf" %>

<a class="skip-link" href="#main">Skip to content</a>

<nav class="navbar" aria-label="Main">
    <a class="brand" href="index.jsp">
        <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
        <span class="brand-word">Wager<b>Mind</b></span>
    </a>

    <div class="nav-links">
        <a href="index.jsp#categories">Categories</a>
        <a href="index.jsp#features">Features</a>
        <a href="index.jsp#how">How it works</a>
    </div>

    <div class="nav-actions">
        <a class="btn btn-ghost btn-sm" href="register.jsp">Create account</a>
    </div>
</nav>

<main class="auth-shell" id="main">

    <!-- ============ ASIDE ============ -->
    <aside class="auth-aside">
        <a class="brand" href="index.jsp">
            <span class="brand-mark"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
            <span class="brand-word">Wager<b>Mind</b></span>
        </a>

        <div class="aside-body">
            <span class="eyebrow on-dark">
                <svg class="icon" aria-hidden="true"><use href="#i-sparkle"/></svg>
                Welcome back
            </span>

            <h2>Small quiz.<br>Big brain energy.</h2>

            <p>
                Log in to pick up your streak, replay a favourite category and
                see how your average score is trending.
            </p>

            <ul class="aside-list">
                <li>
                    <span class="aside-ic"><svg class="icon" aria-hidden="true"><use href="#i-fire"/></svg></span>
                    Keep your daily streak alive
                </li>
                <li>
                    <span class="aside-ic"><svg class="icon" aria-hidden="true"><use href="#i-chart"/></svg></span>
                    Track every score in one place
                </li>
                <li>
                    <span class="aside-ic"><svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg></span>
                    Fresh AI questions every round
                </li>
            </ul>
        </div>

        <p class="aside-foot">
            <svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg>
            Your progress stays tied to your account.
        </p>
    </aside>

    <!-- ============ FORM ============ -->
    <div class="auth-main">
        <h1>Log in</h1>
        <p class="auth-sub">Good to see you again. Ready to beat your last score?</p>

        <%
            String error = request.getParameter("error");
            if (error != null) {
        %>
            <p class="auth-error" role="alert">
                <svg class="icon" aria-hidden="true"><use href="#i-info"/></svg>
                <span>That email and password combination did not work. Please try again.</span>
            </p>
        <%
            }
        %>

        <form class="auth-form" action="login" method="post">

            <div class="field">
                <label for="email">Email address</label>
                <input type="email" id="email" name="email"
                       autocomplete="email" inputmode="email"
                       placeholder="you@example.com" required>
            </div>

            <div class="field">
                <label for="password">Password</label>
                <input type="password" id="password" name="password"
                       autocomplete="current-password"
                       placeholder="Enter your password" required>
            </div>

            <button class="btn btn-primary btn-block btn-lg" type="submit">
                Log in
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </button>
        </form>

        <p class="auth-foot">
            New to WagerMind? <a href="register.jsp">Create a free account</a>
        </p>

        <p class="auth-note">
            <svg class="icon" aria-hidden="true"><use href="#i-lock"/></svg>
            Paste and password managers work here.
        </p>
    </div>

</main>

</body>
</html>
