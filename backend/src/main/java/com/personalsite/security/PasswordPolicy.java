package com.personalsite.security;

import com.personalsite.common.BusinessException;
import org.springframework.http.HttpStatus;

public final class PasswordPolicy {

    private PasswordPolicy() {
    }

    public static void validate(String password, int minLength) {
        if (password == null || password.length() < minLength) {
            throw new BusinessException(
                    "WEAK_PASSWORD",
                    "密码长度至少 " + minLength + " 位",
                    HttpStatus.BAD_REQUEST
            );
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char ch : password.toCharArray()) {
            if (Character.isLetter(ch)) {
                hasLetter = true;
            }
            if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new BusinessException(
                    "WEAK_PASSWORD",
                    "密码需同时包含字母和数字",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
