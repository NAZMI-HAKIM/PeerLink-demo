package com.example.peerlink;

public class NotificationItem {
    private String message;
    private String timestamp;
    private int iconResId;
    private boolean isRead;

    public NotificationItem(String message, String timestamp, int iconResId, boolean isRead) {
        this.message = message;
        this.timestamp = timestamp;
        this.iconResId = iconResId;
        this.isRead = isRead;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getIconResId() {
        return iconResId;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}