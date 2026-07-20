package com.lautarorisso.blogging_platform_api.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
public class RateLimitingFilterTest {

    @InjectMocks
    private RateLimitingFilter rateLimitingFilter;

    @BeforeEach
    void setUp() {
        rateLimitingFilter = new RateLimitingFilter();
    }

    @Test
    void shouldAllowRequestWithinRateLimit() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/posts");
        request.setRemoteAddr("127.0.0.1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        rateLimitingFilter.doFilterInternal(request, response, filterChain);

        assertEquals(200, response.getStatus());
        assertNotNull(response.getHeader("X-Rate-Limit-Remaining"));
    }

    @Test
    void shouldBlockRequestExceedingRateLimit() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/posts");
        request.setRemoteAddr("192.168.1.1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        for (int i = 0; i <= 100; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("GET", "/posts");
            req.setRemoteAddr("192.168.1.1");
            MockHttpServletResponse res = new MockHttpServletResponse();
            rateLimitingFilter.doFilterInternal(req, res, new MockFilterChain());
        }

        MockHttpServletRequest blockedRequest = new MockHttpServletRequest("GET", "/posts");
        blockedRequest.setRemoteAddr("192.168.1.1");
        MockHttpServletResponse blockedResponse = new MockHttpServletResponse();
        rateLimitingFilter.doFilterInternal(blockedRequest, blockedResponse, new MockFilterChain());

        assertEquals(429, blockedResponse.getStatus());
    }

    @Test
    void shouldUseStricterLimitForAuthEndpoints() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/auth/login");
        request.setRemoteAddr("10.0.0.1");
        MockFilterChain filterChain = new MockFilterChain();

        for (int i = 0; i <= 10; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/auth/login");
            req.setRemoteAddr("10.0.0.1");
            MockHttpServletResponse res = new MockHttpServletResponse();
            rateLimitingFilter.doFilterInternal(req, res, new MockFilterChain());
        }

        MockHttpServletRequest blockedRequest = new MockHttpServletRequest("POST", "/auth/login");
        blockedRequest.setRemoteAddr("10.0.0.1");
        MockHttpServletResponse blockedResponse = new MockHttpServletResponse();
        rateLimitingFilter.doFilterInternal(blockedRequest, blockedResponse, new MockFilterChain());

        assertEquals(429, blockedResponse.getStatus());
    }

    @Test
    void shouldTrackIpsSeparately() throws ServletException, IOException {
        for (int i = 0; i <= 100; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("GET", "/posts");
            req.setRemoteAddr("172.16.0.1");
            MockHttpServletResponse res = new MockHttpServletResponse();
            rateLimitingFilter.doFilterInternal(req, res, new MockFilterChain());
        }

        MockHttpServletRequest otherIpRequest = new MockHttpServletRequest("GET", "/posts");
        otherIpRequest.setRemoteAddr("172.16.0.2");
        MockHttpServletResponse otherIpResponse = new MockHttpServletResponse();
        rateLimitingFilter.doFilterInternal(otherIpRequest, otherIpResponse, new MockFilterChain());

        assertEquals(200, otherIpResponse.getStatus());
    }

    private void assertNotNull(String value) {
        org.junit.jupiter.api.Assertions.assertNotNull(value);
    }
}
