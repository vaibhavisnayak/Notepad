package com.example.notepad;

import android.os.Parcel;
import android.os.Parcelable;

public class DiaryEntry implements Parcelable {
    private long id;
    private String title;
    private String date;
    private String content;

    public DiaryEntry(String title, String date, String content) {
        this.title = title;
        this.date = date;
        this.content = content;
    }

    public DiaryEntry(long id, String title, String date, String content) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.content = content;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    protected DiaryEntry(Parcel in) {
        id = in.readLong();
        title = in.readString();
        date = in.readString();
        content = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(title);
        dest.writeString(date);
        dest.writeString(content);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<DiaryEntry> CREATOR = new Creator<DiaryEntry>() {
        @Override
        public DiaryEntry createFromParcel(Parcel in) { return new DiaryEntry(in); }
        @Override
        public DiaryEntry[] newArray(int size) { return new DiaryEntry[size]; }
    };
}