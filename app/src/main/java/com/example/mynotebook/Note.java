package com.example.mynotebook;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
@Entity(tableName = "notes")
public class Note {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String content;
    private boolean pinned;
    @Ignore
    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        this.pinned = false;
    }
    @Ignore
    public Note(int id, String title, String content) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.pinned = false;
    }
    public Note(int id, String title, String content, boolean pinned) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.pinned = pinned;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    public boolean isPinned() {
        return pinned;
    }
    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }
}