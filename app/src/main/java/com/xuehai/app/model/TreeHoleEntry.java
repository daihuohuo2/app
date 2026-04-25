package com.xuehai.app.model;

import java.io.Serializable;

/** Tree hole record written by the user. */
public class TreeHoleEntry implements Serializable {
    private String id;
    private String content;
    private String mood;
    private long timestamp;
    private String date;
    private boolean anonymous;

    /** Creates an empty entry for Gson. */
    public TreeHoleEntry() {
    }

    /** Creates a complete tree hole entry. */
    public TreeHoleEntry(String id, String content, String mood, long timestamp, String date, boolean anonymous) {
        this.id = id;
        this.content = content;
        this.mood = mood;
        this.timestamp = timestamp;
        this.date = date;
        this.anonymous = anonymous;
    }

    /** Returns the unique id. */
    public String getId() {
        return id;
    }

    /** Returns the content text. */
    public String getContent() {
        return content;
    }

    /** Returns the mood label. */
    public String getMood() {
        return mood;
    }

    /** Returns the timestamp. */
    public long getTimestamp() {
        return timestamp;
    }

    /** Returns the date string. */
    public String getDate() {
        return date;
    }

    /** Returns whether the entry is anonymous. */
    public boolean isAnonymous() {
        return anonymous;
    }
}
