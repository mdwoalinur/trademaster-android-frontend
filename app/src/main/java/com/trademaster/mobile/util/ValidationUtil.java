package com.trademaster.mobile.util;

import android.text.TextUtils;
import android.util.Patterns;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isNotEmpty(String value) {
        return !isEmpty(value);
    }

    public static boolean isValidEmail(String email) {
        return !isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static String safeString(String value) {
        return TextUtils.isEmpty(value) ? "" : value;
    }
}
