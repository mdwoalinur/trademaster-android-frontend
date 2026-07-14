package com.trademaster.mobile.util;

import com.trademaster.mobile.network.ApiConfig;

public final class ImageUrlUtil {

    private ImageUrlUtil() {
    }

    public static String resolveProductImageUrl(String imageUrl) {
        return resolveStaticUrl(imageUrl);
    }

    public static String resolveCustomerPhotoUrl(String photoUrl) {
        return resolveStaticUrl(photoUrl);
    }

    private static String resolveStaticUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return "";
        }
        String normalized = imageUrl.trim().replace('\\', '/');
        if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
            return normalized;
        }
        if (normalized.matches("^[A-Za-z]:/.*") || normalized.startsWith("//")) {
            return "";
        }
        if (normalized.startsWith("/")) {
            return trimTrailingSlash(ApiConfig.STATIC_BASE_URL) + normalized;
        }
        return trimTrailingSlash(ApiConfig.STATIC_BASE_URL) + "/" + normalized;
    }

    private static String trimTrailingSlash(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(0, end);
    }
}
