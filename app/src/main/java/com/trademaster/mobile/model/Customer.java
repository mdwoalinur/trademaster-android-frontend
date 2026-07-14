package com.trademaster.mobile.model;

import org.json.JSONObject;

import java.math.BigDecimal;

public class Customer {

    private Long customerId;
    private String customerCode;
    private String customerName;
    private String customerType;
    private String email;
    private String phone;
    private String mobile;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private BigDecimal creditLimit;
    private BigDecimal openingBalance;
    private BigDecimal currentBalance;
    private String gstNumber;
    private String photoUrl;
    private Boolean status;
    private String createdAt;
    private String updatedAt;

    public static Customer fromJson(JSONObject jsonObject) {
        Customer customer = new Customer();
        customer.customerId = readLong(jsonObject, "customerId");
        customer.customerCode = readString(jsonObject, "customerCode");
        customer.customerName = readString(jsonObject, "customerName");
        customer.customerType = readString(jsonObject, "customerType");
        customer.email = readString(jsonObject, "email");
        customer.phone = readString(jsonObject, "phone");
        customer.mobile = readString(jsonObject, "mobile");
        customer.address = readString(jsonObject, "address");
        customer.city = readString(jsonObject, "city");
        customer.state = readString(jsonObject, "state");
        customer.postalCode = readString(jsonObject, "postalCode");
        customer.country = readString(jsonObject, "country");
        customer.creditLimit = readDecimal(jsonObject, "creditLimit");
        customer.openingBalance = readDecimal(jsonObject, "openingBalance");
        customer.currentBalance = readDecimal(jsonObject, "currentBalance");
        customer.gstNumber = readString(jsonObject, "gstNumber");
        customer.photoUrl = readString(jsonObject, "photoUrl");
        customer.status = readBoolean(jsonObject, "status");
        customer.createdAt = readString(jsonObject, "createdAt");
        customer.updatedAt = readString(jsonObject, "updatedAt");
        return customer;
    }

    private static String readString(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        String value = jsonObject.optString(key, null);
        return value == null || value.trim().isEmpty() ? null : value;
    }

    private static Long readLong(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        try {
            return jsonObject.getLong(key);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Boolean readBoolean(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        try {
            return jsonObject.getBoolean(key);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static BigDecimal readDecimal(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        try {
            return new BigDecimal(jsonObject.get(key).toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerType() {
        return customerType;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMobile() {
        return mobile;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public Boolean getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
