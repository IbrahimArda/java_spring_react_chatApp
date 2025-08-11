package com.ibardo77.chatApp.service;

import com.ibardo77.chatApp.dto.MessageDto;
import com.ibardo77.chatApp.exception.MessageNotFoundException;
import com.ibardo77.chatApp.mapper.MessageMapper;
import com.ibardo77.chatApp.model.Message;
import com.ibardo77.chatApp.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public List<MessageDto> getAllMessages(Long user1Id, Long user2Id){
        List<Message> messages = messageRepository.findMessagesBetweenUsers(user1Id, user2Id);
        List<MessageDto> dtoList = messages.stream()
                .map(MessageMapper::toDto).toList();

        return dtoList;
    }

    public void markAsSeen(Long messageId, Long viewerId){

        System.out.println("Görüldü mesaj id: " + messageId);
        Message msg = messageRepository.findById(messageId).orElseThrow(() -> new MessageNotFoundException("Mesaj bulunamadı"));

        if(!msg.getReceiver().getId().equals(viewerId)){
            throw new RuntimeException("sadece alıcı mesajı görülmüş yapabilir!");
        }

        msg.setSeen(true);
        messageRepository.save(msg);
    }


}
