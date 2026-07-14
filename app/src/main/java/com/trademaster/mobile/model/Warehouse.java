package com.trademaster.mobile.model;

import org.json.JSONObject;

public class Warehouse {

    private Long id;
    private String warehouseCode;
    private String name;
    private String location;
    private String status;

    public static Warehouse fromJson(JSONObject jsonObject) {
        Warehouse warehouse = new Warehouse();
        warehouse.id = readLong(jsonObject, "id");
        warehouse.warehouseCode = readString(jsonObject, "warehouseCode");
        warehouse.name = readString(jsonObject, "name");
        warehouse.location = readString(jsonObject, "location");
        warehouse.status = readString(jsonObject, "status");
        return warehouse;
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

    public Long getId() { return id; }
    public String getWarehouseCode() { return warehouseCode; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
}
