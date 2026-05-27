package com.personalsite.common;

public record ApiError(String code, String message, Object details) {
}
