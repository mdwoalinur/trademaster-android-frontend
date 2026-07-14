package com.trademaster.mobile.model;

import org.json.JSONObject;

public class RecentSale {

    private Long saleId;
    private String invoiceNo;
    private Long customerId;
    private String saleDate;
    private Double totalAmount;
    private String paymentStatus;
    private String status;

    public static RecentSale fromJson(JSONObject jsonObject) {
        RecentSale sale = new RecentSale();
        sale.setSaleId(readLong(jsonObject, "saleId"));
        sale.setInvoiceNo(readString(jsonObject, "invoiceNo"));
        sale.setCustomerId(readLong(jsonObject, "customerId"));
        sale.setSaleDate(readString(jsonObject, "saleDate"));
        sale.setTotalAmount(readDouble(jsonObject, "totalAmount"));
        sale.setPaymentStatus(readString(jsonObject, "paymentStatus"));
        sale.setStatus(readString(jsonObject, "status"));
        return sale;
    }

    private static String readString(JSONObject jsonObject, String key) {
        return jsonObject.isNull(key) ? "" : jsonObject.optString(key, "");
    }

    private static Long readLong(JSONObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.isNull(key) ? jsonObject.optLong(key) : null;
    }

    private static Double readDouble(JSONObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.isNull(key) ? jsonObject.optDouble(key) : null;
    }

    public Long getSaleId() {
        return saleId;
    }

    public void setSaleId(Long saleId) {
        this.saleId = saleId;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
