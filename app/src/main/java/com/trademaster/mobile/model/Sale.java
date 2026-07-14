package com.trademaster.mobile.model;

import org.json.JSONObject;

import java.math.BigDecimal;

public class Sale {

    private Long saleId;
    private String invoiceNo;
    private Long customerId;
    private Long warehouseId;
    private Long userId;
    private String saleDate;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal dueAmount;
    private String paymentStatus;
    private String notes;
    private String status;
    private String createdAt;

    public static Sale fromJson(JSONObject jsonObject) {
        Sale sale = new Sale();
        sale.saleId = readLong(jsonObject, "saleId");
        sale.invoiceNo = readString(jsonObject, "invoiceNo");
        sale.customerId = readLong(jsonObject, "customerId");
        sale.warehouseId = readLong(jsonObject, "warehouseId");
        sale.userId = readLong(jsonObject, "userId");
        sale.saleDate = readString(jsonObject, "saleDate");
        sale.subtotal = readDecimal(jsonObject, "subtotal");
        sale.discountAmount = readDecimal(jsonObject, "discountAmount");
        sale.taxAmount = readDecimal(jsonObject, "taxAmount");
        sale.totalAmount = readDecimal(jsonObject, "totalAmount");
        sale.paidAmount = readDecimal(jsonObject, "paidAmount");
        sale.dueAmount = readDecimal(jsonObject, "dueAmount");
        sale.paymentStatus = readString(jsonObject, "paymentStatus");
        sale.notes = readString(jsonObject, "notes");
        sale.status = readString(jsonObject, "status");
        sale.createdAt = readString(jsonObject, "createdAt");
        return sale;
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

    public Long getSaleId() { return saleId; }
    public String getInvoiceNo() { return invoiceNo; }
    public Long getCustomerId() { return customerId; }
    public Long getWarehouseId() { return warehouseId; }
    public Long getUserId() { return userId; }
    public String getSaleDate() { return saleDate; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public BigDecimal getDueAmount() { return dueAmount; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getNotes() { return notes; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
