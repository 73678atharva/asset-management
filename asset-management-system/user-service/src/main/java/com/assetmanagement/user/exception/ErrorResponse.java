package com.assetmanagement.user.exception;

import com.assetmanagement.user.config.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        String traceId,
        List<FieldViolation> validationErrors
) {

    public record FieldViolation(String field, String message) {
    }

    public static ErrorResponse of(HttpStatus status, String code, String message,
                                   String path, List<FieldViolation> violations) {
        return new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                code,
                message,
                path,
                MDC.get(CorrelationIdFilter.MDC_KEY),
                violations);
    }
}