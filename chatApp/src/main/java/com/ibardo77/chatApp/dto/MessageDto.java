package com.ibardo77.chatApp.dto;

import com.ibardo77.chatApp.model.User;

import java.time.LocalDateTime;

public class MessageDto {

    private Long id;
    private Long from;
    private Long to;
    private String text;
    private LocalDateTime timeStamp;

    private boolean seen;

    // constructor
    public MessageDto() {}

    public MessageDto(Long id, Long from, Long to, String text, LocalDateTime timeStamp, Boolean seen) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.text = text;
        this.timeStamp = timeStamp;
        this.seen = seen;
    }

    // getter & setter'lar
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFrom() {
        return from;
    }

    public void setFrom(Long from) {
        this.from = from;
    }

    public Long getTo() {
        return to;
    }

    public void setTo(Long to) {
        this.to = to;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(LocalDateTime timeStamp) {
        this.timeStamp = timeStamp;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }
}
