package com.insurance.clientpolicy.exception;

import java.util.Map;

public record ErrorResponse(int status, String message, Map<String, String> errors) {
}
