package com.ibardo77.chatApp.controller;

import com.ibardo77.chatApp.dto.MessageDto;
import com.ibardo77.chatApp.model.Message;
import com.ibardo77.chatApp.response.ApiResponse;
import com.ibardo77.chatApp.security.user.ChatUserDetails;
import com.ibardo77.chatApp.service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {

private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }


    @GetMapping("/users/{user1Id}/{user2Id}")
    public ResponseEntity<ApiResponse> getMessagesBetween(@PathVariable Long user1Id, @PathVariable Long user2Id){
        List<MessageDto> list = messageService.getAllMessages(user1Id, user2Id);
        return ResponseEntity.ok(new ApiResponse("Mesajlar bulundu!", list));
    }


    @PutMapping("/{messageId}/seen")
    public ResponseEntity<ApiResponse> seenMessage(@PathVariable Long messageId, @AuthenticationPrincipal ChatUserDetails currentUser){
        System.out.println("messaggeeeeeeee id : "+ messageId);
         messageService.markAsSeen(messageId, currentUser.getId());
         return ResponseEntity.ok(new ApiResponse("Mesaj görüldü!", null));

    }


}
