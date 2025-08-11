package com.ibardo77.chatApp.model;

public class MessagePayload {

    private Long from;
    private Long to;
    private String text;

  private String type;
  private Long messageId;

  //string olarak alabiliriz çünkü mapper onu ıso formatıyla çözer
  private String timeStamp;

    public MessagePayload(Long from, Long to, String text, String type, Long messageId, String timeStamp){
        this.from = from;
        this.to = to;
        this.text = text;
        this.type = type;
        this.messageId = messageId;
        this.timeStamp = timeStamp;
    }

    public MessagePayload(){}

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
}
