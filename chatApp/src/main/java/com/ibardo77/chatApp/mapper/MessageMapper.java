package com.ibardo77.chatApp.mapper;

import com.ibardo77.chatApp.dto.MessageDto;
import com.ibardo77.chatApp.model.Message;

public class MessageMapper {

    public static MessageDto toDto(Message message){
        if (message ==null){
            return null;
        }

        MessageDto messageDto = new MessageDto();
        messageDto.setFrom(message.getSender().getId());
        messageDto.setTo(message.getReceiver().getId());
        messageDto.setText(message.getContent());
        messageDto.setId(message.getId());
        messageDto.setTimeStamp(message.getTimeStamp());
        messageDto.setSeen(message.isSeen());

        return messageDto;
    }

}
