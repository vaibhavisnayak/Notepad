package com.example.notepad;

public class TrashItem {
    private long id; // ID from the *trash* table
    private String title;
    private String description;
    private String deletedDate;
    private TrashType type;

    public TrashItem(long id, String title, String description, String deletedDate, TrashType type) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.deletedDate = deletedDate;
        this.type = type;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDeletedDate() { return deletedDate; }
    public TrashType getType() { return type; }
}