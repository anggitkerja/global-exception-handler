package com.global_exception_handler.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1) // Ensures it runs after TraceIdFilter
public class ApiLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Skip logging for actuator endpoints or other noisy endpoints
        if (request.getRequestURI().contains("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, 10000);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();
        log.info("API Request  - Method: [{}] URI: [{}]", request.getMethod(), request.getRequestURI());

        try {
            // Proceed with the request through the filter chain
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            logRequestAndResponse(wrappedRequest, wrappedResponse, duration);
            
            // Critical: copy the response body back so the client actually receives it
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void logRequestAndResponse(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, long duration) {
        String requestBody = getStringValue(request.getContentAsByteArray(), request.getCharacterEncoding());
        String responseBody = getStringValue(response.getContentAsByteArray(), response.getCharacterEncoding());

        log.info("API Response - Status: [{}] Time Taken: [{}ms] Request Payload: {} Response Payload: {}", response.getStatus(), duration, requestBody, responseBody);
    }

    private String getStringValue(byte[] contentAsByteArray, String characterEncoding) {
        try {
            if (contentAsByteArray == null || contentAsByteArray.length == 0) {
                return "";
            }
            String content = new String(contentAsByteArray, characterEncoding != null ? characterEncoding : "UTF-8");
            // Normalize spaces to prevent huge multi-line payloads taking up too much vertical log space
            return content.replaceAll("\\s+", " ").trim();
        } catch (UnsupportedEncodingException e) {
            log.warn("Failed to parse content string", e);
            return "[unknown]";
        }
    }
}
