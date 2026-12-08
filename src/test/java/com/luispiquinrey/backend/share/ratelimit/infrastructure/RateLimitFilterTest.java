package com.luispiquinrey.backend.share.ratelimit.infrastructure;

import com.luispiquinrey.backend.share.ratelimit.CheckRateLimit;
import com.luispiquinrey.backend.share.ratelimit.ClientAddress;
import com.luispiquinrey.backend.share.ratelimit.RateLimitDecision;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock
    private CheckRateLimit checkRateLimit;

    @Mock
    private FilterChain filterChain;

    private MockHttpServletRequest request(String method, String path) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRemoteAddr("172.18.0.5");
        return request;
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldContinueWhenAllowed() throws Exception {
        MockHttpServletRequest request = request("POST", "/v1/auth/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(checkRateLimit.check(any(), any())).thenReturn(RateLimitDecision.allow());

        new RateLimitFilter(checkRateLimit).doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertEquals(200, response.getStatus());
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldRejectWithProblemAndRetryAfterWhenLimited() throws Exception {
        MockHttpServletRequest request = request("POST", "/v1/auth/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(checkRateLimit.check(any(), any())).thenReturn(RateLimitDecision.reject(Duration.ofMillis(5_200)));

        new RateLimitFilter(checkRateLimit).doFilter(request, response, filterChain);

        verify(filterChain, never()).doFilter(any(), any());
        assertEquals(429, response.getStatus());
        assertEquals("6", response.getHeader(HttpHeaders.RETRY_AFTER));
        assertTrue(MediaType.APPLICATION_PROBLEM_JSON.isCompatibleWith(MediaType.parseMediaType(response.getContentType())));
        assertTrue(response.getContentAsString().contains("\"code\":\"RATE_LIMIT_ERROR\""));
        assertTrue(response.getContentAsString().contains(RateLimitFilter.TOO_MANY_REQUESTS_MESSAGE));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldIdentifyClientsByCloudflareHeader() throws Exception {
        MockHttpServletRequest request = request("GET", "/v1/notes");
        request.addHeader(RateLimitFilter.CLIENT_ADDRESS_HEADER, "203.0.113.7");
        when(checkRateLimit.check("/v1/notes", new ClientAddress("203.0.113.7")))
                .thenReturn(RateLimitDecision.allow());

        new RateLimitFilter(checkRateLimit).doFilter(request, new MockHttpServletResponse(), filterChain);

        verify(checkRateLimit).check("/v1/notes", new ClientAddress("203.0.113.7"));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldFallBackToRemoteAddressWithoutCloudflareHeader() throws Exception {
        MockHttpServletRequest request = request("GET", "/v1/notes");
        when(checkRateLimit.check("/v1/notes", new ClientAddress("172.18.0.5")))
                .thenReturn(RateLimitDecision.allow());

        new RateLimitFilter(checkRateLimit).doFilter(request, new MockHttpServletResponse(), filterChain);

        verify(checkRateLimit).check("/v1/notes", new ClientAddress("172.18.0.5"));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldSkipHealthChecksAndPreflightRequests() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(checkRateLimit);

        filter.doFilter(request("GET", "/actuator/health/readiness"), new MockHttpServletResponse(), filterChain);
        filter.doFilter(request("OPTIONS", "/v1/notes"), new MockHttpServletResponse(), filterChain);

        verifyNoInteractions(checkRateLimit);
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldRoundRetryAfterUpToWholeSeconds() {
        assertEquals(1, RateLimitFilter.retryAfterSeconds(Duration.ZERO));
        assertEquals(1, RateLimitFilter.retryAfterSeconds(Duration.ofMillis(1)));
        assertEquals(5, RateLimitFilter.retryAfterSeconds(Duration.ofSeconds(5)));
        assertEquals(6, RateLimitFilter.retryAfterSeconds(Duration.ofMillis(5_001)));
    }
}
