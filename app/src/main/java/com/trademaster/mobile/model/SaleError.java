package com.trademaster.mobile.model;

public class SaleError {

    private final int statusCode;
    private final String message;

    public SaleError(int statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
    }

    public int getStatusCode() { return statusCode; }
    public String getMessage() { return message; }
    public boolean isUnauthorized() { return statusCode == 401; }
}
