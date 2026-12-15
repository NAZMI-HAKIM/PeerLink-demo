package com.example.peerlink;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PeerLink.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_GROUPS = "study_groups";
    private static final String TABLE_NOTIFICATIONS = "notifications";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createGroupsTable = "CREATE TABLE " + TABLE_GROUPS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "description TEXT, " +
                "max_members INTEGER, " +
                "schedule TEXT, " +
                "created_by_me INTEGER DEFAULT 1, " +
                "is_joined INTEGER DEFAULT 0)";

        String createNotificationsTable = "CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "message TEXT NOT NULL, " +
                "time_ago TEXT NOT NULL, " +
                "icon_res_id INTEGER NOT NULL, " +
                "is_read INTEGER DEFAULT 0)";

        db.execSQL(createGroupsTable);
        db.execSQL(createNotificationsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_GROUPS +
                    " ADD COLUMN created_by_me INTEGER DEFAULT 1");

            db.execSQL("ALTER TABLE " + TABLE_GROUPS +
                    " ADD COLUMN is_joined INTEGER DEFAULT 0");
        }

        if (oldVersion < 3) {
            String createNotificationsTable = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTIFICATIONS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "message TEXT NOT NULL, " +
                    "time_ago TEXT NOT NULL, " +
                    "icon_res_id INTEGER NOT NULL, " +
                    "is_read INTEGER DEFAULT 0)";
            db.execSQL(createNotificationsTable);
        }
    }

    // Create a new study group
    public boolean insertGroup(String title, String category,
                               String description, int maxMembers,
                               String schedule) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("category", category);
        values.put("description", description);
        values.put("max_members", maxMembers);
        values.put("schedule", schedule);
        values.put("created_by_me", 1);
        values.put("is_joined", 0);

        long result = db.insert(TABLE_GROUPS, null, values);
        db.close();

        return result != -1;
    }

    // Get all groups for Find Groups page
    public List<StudyGroup> getAllGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS + " ORDER BY id DESC");
    }

    // Get groups created by this user
    public List<StudyGroup> getCreatedGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS +
                " WHERE created_by_me = 1 ORDER BY id DESC");
    }

    // Get groups joined by this user
    public List<StudyGroup> getJoinedGroups() {
        return getGroups("SELECT id, title, category, max_members, schedule " +
                "FROM " + TABLE_GROUPS +
                " WHERE is_joined = 1 ORDER BY id DESC");
    }

    // Shared method to retrieve group data
    private List<StudyGroup> getGroups(String query) {

        List<StudyGroup> groupList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String category = cursor.getString(2);
                int maxMembers = cursor.getInt(3);
                String schedule = cursor.getString(4);

                String members = "0/" + maxMembers + " members";

                groupList.add(new StudyGroup(
                        id, title, category, members, schedule
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return groupList;
    }

    // Join a group
    public boolean joinGroup(int groupId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_joined", 1);

        int result = db.update(
                TABLE_GROUPS,
                values,
                "id = ?",
                new String[]{String.valueOf(groupId)}
        );

        db.close();
        return result > 0;
    }

    // Leave a group
    public boolean leaveGroup(int groupId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_joined", 0);

        int result = db.update(
                TABLE_GROUPS,
                values,
                "id = ?",
                new String[]{String.valueOf(groupId)}
        );

        db.close();
        return result > 0;
    }

    // Insert a notification
    public boolean insertNotification(String message, String timeAgo, int iconResId, boolean isRead) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("message", message);
        values.put("time_ago", timeAgo);
        values.put("icon_res_id", iconResId);
        values.put("is_read", isRead ? 1 : 0);

        long result = db.insert(TABLE_NOTIFICATIONS, null, values);
        db.close();

        return result != -1;
    }

    // Get notifications filtered by read status (false = unread, true = read)
    public List<NotificationItem> getNotificationsByReadStatus(boolean isRead) {
        List<NotificationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT message, time_ago, icon_res_id, is_read FROM " + TABLE_NOTIFICATIONS +
                        " WHERE is_read = ? ORDER BY id DESC",
                new String[]{isRead ? "1" : "0"}
        );

        if (cursor.moveToFirst()) {
            do {
                String message = cursor.getString(0);
                String timeAgo = cursor.getString(1);
                int iconResId = cursor.getInt(2);
                boolean readFlag = cursor.getInt(3) == 1;

                list.add(new NotificationItem(message, timeAgo, iconResId, readFlag));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return list;
    }

    // Mark all unread notifications as read
    public void markAllNotificationsAsRead() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_read", 1);
        db.update(TABLE_NOTIFICATIONS, values, "is_read = ?", new String[]{"0"});
        db.close();
    }

    // Delete all read notifications
    public void clearReadNotifications() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTIFICATIONS, "is_read = ?", new String[]{"1"});
        db.close();
    }

    // Count unread notifications for HomeActivity badge
    public int getUnreadNotificationCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_NOTIFICATIONS + " WHERE is_read = 0",
                null
        );

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return count;
    }
}
