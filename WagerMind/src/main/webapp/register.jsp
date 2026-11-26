<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#6c4bf4">
    <title>Create your account — WagerMind</title>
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
        <a class="btn btn-ghost btn-sm" href="login.jsp">Log in</a>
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
                <svg class="icon" aria-hidden="true"><use href="#i-bolt"/></svg>
                Free to play
            </span>

            <h2>Pick a topic.<br>Beat the clock.</h2>

            <p>
                Create your account once and every quiz, score and streak is
                saved to your dashboard automatically.
            </p>

            <ul class="aside-list">
                <li>
                    <span class="aside-ic"><svg class="icon" aria-hidden="true"><use href="#i-globe"/></svg></span>
                    Six categories to explore
                </li>
                <li>
                    <span class="aside-ic"><svg class="icon" aria-hidden="true"><use href="#i-timer"/></svg></span>
                    Choose your own difficulty and timer
                </li>
                <li>
                    <span class="aside-ic"><svg class="icon" aria-hidden="true"><use href="#i-trophy"/></svg></span>
                    Build a personal best worth sharing
                </li>
            </ul>
        </div>

        <p class="aside-foot">
            <svg class="icon" aria-hidden="true"><use href="#i-check"/></svg>
            No downloads. Runs right in your browser.
        </p>
    </aside>

    <!-- ============ FORM ============ -->
    <div class="auth-main">
        <h1>Join WagerMind</h1>
        <p class="auth-sub">Three fields and you are in. Your first quiz is one click away.</p>

        <%
            String error = request.getParameter("error");

            if ("mismatch".equals(error)) {
        %>
            <p class="auth-error" role="alert">
                <svg class="icon" aria-hidden="true"><use href="#i-info"/></svg>
                <span>Those passwords did not match. Please try again.</span>
            </p>
        <%
            } else if (error != null) {
        %>
            <p class="auth-error" role="alert">
                <svg class="icon" aria-hidden="true"><use href="#i-info"/></svg>
                <span>We could not create that account. Try a different username or email.</span>
            </p>
        <%
            }
        %>

        <form class="auth-form" action="register" method="post">

            <div class="field">
                <label for="username">Username</label>
                <input type="text" id="username" name="username"
                       autocomplete="username" minlength="3"
                       placeholder="Pick a display name" required>
            </div>

            <div class="field">
                <label for="email">Email address</label>
                <input type="email" id="email" name="email"
                       autocomplete="email" inputmode="email"
                       placeholder="you@example.com" required>
            </div>

            <div class="field">
                <label for="password">Password</label>
                <input type="password" id="password" name="password"
                       autocomplete="new-password" minlength="8"
                       placeholder="At least 8 characters" required>
            </div>

            <div class="field">
                <label for="confirmPassword">Confirm password</label>
                <input type="password" id="confirmPassword" name="confirmPassword"
                       autocomplete="new-password" minlength="8"
                       placeholder="Type it once more" required>
            </div>

            <button class="btn btn-primary btn-block btn-lg" type="submit">
                Create my account
                <svg class="icon icon-arrow" aria-hidden="true"><use href="#i-arrow-right"/></svg>
            </button>
        </form>

        <p class="auth-foot">
            Already have an account? <a href="login.jsp">Log in instead</a>
        </p>

        <p class="auth-note">
            <svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg>
            Your details are only used to save your quiz progress.
        </p>
    </div>

</main>

</body>
</html>
