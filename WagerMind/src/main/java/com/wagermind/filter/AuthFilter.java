package com.wagermind.filter;

import java.io.IOException;

import com.wagermind.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
    "/protected/*",
    "/dashboard",
    "/quiz.jsp",
    "/quiz-play.jsp",
    "/quiz-result.jsp",
    "/quiz-history",
    "/start-quiz",
    "/submit-quiz"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        // Prevent caching of protected pages
        httpResponse.setHeader("Cache-Control",
                "no-cache, no-store, must-revalidate");
        httpResponse.setHeader("Pragma", "no-cache");
        httpResponse.setDateHeader("Expires", 0);

        // Get existing session without creating a new one
        HttpSession session = httpRequest.getSession(false);

        // Redirect if session does not exist
        if (session == null) {
            redirectToLogin(httpRequest, httpResponse);
            return;
        }

        // Validate logged-in user
        Object sessionUser = session.getAttribute("loggedInUser");

        if (!(sessionUser instanceof User)) {
            redirectToLogin(httpRequest, httpResponse);
            return;
        }

        // User is authenticated
        chain.doFilter(request, response);
    }

    private void redirectToLogin(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
    }
}