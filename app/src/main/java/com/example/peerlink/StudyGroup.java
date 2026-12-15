
package com.example.peerlink;

public class StudyGroup {

    private int id;
    private String title;
    private String category;
    private String members;
    private String schedule;

    // Existing constructor
    public StudyGroup(String title, String category,
                      String members, String schedule) {
        this(0, title, category, members, schedule);
    }

    // New constructor with group ID
    public StudyGroup(int id, String title, String category,
                      String members, String schedule) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.members = members;
        this.schedule = schedule;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getMembers() {
        return members;
    }

    public String getSchedule() {
        return schedule;
    }
}
