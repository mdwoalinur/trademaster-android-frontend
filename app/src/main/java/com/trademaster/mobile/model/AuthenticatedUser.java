package com.trademaster.mobile.model;

import org.json.JSONObject;

public class AuthenticatedUser {

    private long userId;
    private String username;
    private String fullName;
    private String email;
    private long roleId;
    private String roleName;
    private String roleDisplayName;
    private boolean active;
    private String status;

    public static AuthenticatedUser fromJson(JSONObject jsonObject) {
        AuthenticatedUser user = new AuthenticatedUser();
        user.setUserId(jsonObject.optLong("userId", 0L));
        user.setUsername(readString(jsonObject, "username"));
        user.setFullName(readString(jsonObject, "fullName"));
        user.setEmail(readString(jsonObject, "email"));
        user.setRoleId(jsonObject.optLong("roleId", 0L));
        user.setRoleName(readString(jsonObject, "roleName"));
        user.setRoleDisplayName(readString(jsonObject, "roleDisplayName"));
        user.setActive(jsonObject.optBoolean("isActive", true));
        user.setStatus(readString(jsonObject, "status"));
        return user;
    }

    public String getDisplayName() {
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName;
        }
        return username == null ? "" : username;
    }

    public boolean hasRequiredSessionFields() {
        return userId > 0L && username != null && !username.trim().isEmpty();
    }

    private static String readString(JSONObject jsonObject, String key) {
        if (jsonObject.isNull(key)) {
            return "";
        }
        return jsonObject.optString(key, "");
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getRoleId() {
        return roleId;
    }

    public void setRoleId(long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleDisplayName() {
        return roleDisplayName;
    }

    public void setRoleDisplayName(String roleDisplayName) {
        this.roleDisplayName = roleDisplayName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
