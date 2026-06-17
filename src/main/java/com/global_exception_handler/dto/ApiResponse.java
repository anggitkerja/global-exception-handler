package com.global_exception_handler.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private String status;
    private String message;
    
    @JsonProperty("trace_id")
    private String traceId;
    
    private T data;

    public static <T> ApiResponse<T> success(String message, T data) {
        String traceId = org.slf4j.MDC.get("traceId");
        if (traceId == null) traceId = UUID.randomUUID().toString();
        return new ApiResponse<>(com.global_exception_handler.constant.AppConstants.STATUS_SUCCESS, message, traceId, data);
    }

    public static <T> ApiResponse<T> failed(String message, T data) {
        String traceId = org.slf4j.MDC.get("traceId");
        if (traceId == null) traceId = UUID.randomUUID().toString();
        return new ApiResponse<>(com.global_exception_handler.constant.AppConstants.STATUS_FAILED, message, traceId, data);
    }
}
