package com.trademaster.mobile.model;

public class DashboardStat {

    private String label;
    private String value;
    private int iconResId;

    public DashboardStat(String label, String value, int iconResId) {
        this.label = label;
        this.value = value;
        this.iconResId = iconResId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }
}
