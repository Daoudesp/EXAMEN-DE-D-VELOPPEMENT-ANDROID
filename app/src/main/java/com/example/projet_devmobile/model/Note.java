package com.example.projet_devmobile.model;

public class Note {

    private long id;
    private String title;
    private String content;
    private String colorHex;
    private long createdAt;
    private boolean favorite;

    public Note() {
    }

    public Note(long id, String title, String content, String colorHex, long createdAt, boolean favorite) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.colorHex = colorHex;
        this.createdAt = createdAt;
        this.favorite = favorite;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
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

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public boolean isEmpty() {
        return title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty();
    }
}
