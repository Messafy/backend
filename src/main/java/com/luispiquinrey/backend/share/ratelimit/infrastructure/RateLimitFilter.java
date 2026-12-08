package com.luispiquinrey.backend.share.ratelimit.infrastructure;

import com.luispiquinrey.backend.share.ratelimit.CheckRateLimit;
import com.luispiquinrey.backend.share.ratelimit.ClientAddress;
import com.luispiquinrey.backend.share.ratelimit.RateLimitDecision;
import com.luispiquinrey.backend.share.presentation.Problems;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class RateLimitFilter extends OncePerRequestFilter {

    static final String CLIENT_ADDRESS_HEADER = "CF-Connecting-IP";
    static final String TOO_MANY_REQUESTS_MESSAGE = "too many requests, try again later";
    private static final String UNLIMITED_PATH_PREFIX = "/actuator/";

    private final CheckRateLimit checkRateLimit;

    public RateLimitFilter(CheckRateLimit checkRateLimit) {
        this.checkRateLimit = checkRateLimit;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return HttpMethod.OPTIONS.matches(request.getMethod())
                || request.getRequestURI().startsWith(UNLIMITED_PATH_PREFIX);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        RateLimitDecision decision = checkRateLimit.check(request.getRequestURI(), clientAddress(request));
        if (decision.allowed()) {
            filterChain.doFilter(request, response);
            return;
        }
        reject(response, decision.retryAfter());
    }

    private static ClientAddress clientAddress(HttpServletRequest request) {
        String forwarded = request.getHeader(CLIENT_ADDRESS_HEADER);
        return new ClientAddress(forwarded == null || forwarded.isBlank() ? request.getRemoteAddr() : forwarded);
    }

    private static void reject(HttpServletResponse response, Duration retryAfter) throws IOException {
        HttpStatus status = HttpStatus.TOO_MANY_REQUESTS;
        response.setStatus(status.value());
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfterSeconds(retryAfter)));
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write((
                "{\"type\":\"about:blank\",\"title\":\"%s\",\"status\":%d,"
                        + "\"detail\":\"%s\",\"code\":\"%s\",\"message\":\"%s\"}"
        ).formatted(status.getReasonPhrase(), status.value(), TOO_MANY_REQUESTS_MESSAGE,
                Problems.codeFor(status), TOO_MANY_REQUESTS_MESSAGE));
    }

    static long retryAfterSeconds(Duration retryAfter) {
        long seconds = retryAfter.toSeconds();
        boolean hasFraction = retryAfter.toNanosPart() > 0;
        return Math.max(1, hasFraction ? seconds + 1 : seconds);
    }
}
