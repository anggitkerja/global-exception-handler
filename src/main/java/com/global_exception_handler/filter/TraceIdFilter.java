package com.global_exception_handler.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter implements Filter {

    public static final String TRACE_ID = "traceId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        boolean mdcAdded = false;
        try {
            // Check if Micrometer already put it there
            if (MDC.get(TRACE_ID) == null) {
                // Generate a W3C-compliant 32-character hex trace ID (no hyphens)
                String traceId = UUID.randomUUID().toString().replace("-", "");
                MDC.put(TRACE_ID, traceId);
                mdcAdded = true;
            }
            chain.doFilter(request, response);
        } finally {
            if (mdcAdded) {
                MDC.remove(TRACE_ID);
            }
        }
    }
}
