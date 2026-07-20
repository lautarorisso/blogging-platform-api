package com.lautarorisso.blogging_platform_api.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ValidationErrorResponse(int status, String message, String errorCode, LocalDateTime timestamp,
        String path, Map<String, String> errors) {
}
