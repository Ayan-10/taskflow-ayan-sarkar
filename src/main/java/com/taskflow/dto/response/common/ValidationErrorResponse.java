package com.taskflow.dto.response.common;

import java.util.Map;

public record ValidationErrorResponse(String error, Map<String, String> fields) {
}
