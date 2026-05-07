package dev.rabauer.rest.error;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String rule,
        String message,
        String field,
        Long conflictingTimetableId) {

    public ErrorResponse(String message) {
        this(null, message, null, null);
    }

    public ErrorResponse(String rule, String message, String field) {
        this(rule, message, field, null);
    }
}
