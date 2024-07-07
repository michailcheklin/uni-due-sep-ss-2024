package com.example.backend.Chat;

import com.example.backend.Benutzer.Benutzer_Service;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Transactional
@RequestMapping("/chat")
@CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private Benutzer_Service loginService;

    @Autowired
    private MessageRepository messageRepository;

    @GetMapping("/getList/{sessionId}")
    public ResponseEntity<List<ChatRoom>> getChatRoomList(@PathVariable String sessionId) {
        return new ResponseEntity<List<ChatRoom>>(this.chatService.getChatRooms(sessionId), HttpStatus.OK);
    }

    @PostMapping("/sendMessage/{chatRoomId}")
    public ResponseEntity<String> sendMessage(@PathVariable Long chatRoomId, @RequestParam String sessionId, @RequestParam String message) {
        if (this.chatService.addNewMessage(sessionId, chatRoomId, message))
            return new ResponseEntity<>("Nachricht gesendet.", HttpStatus.OK);
        return new ResponseEntity<>("Etwas ist schief gelaufen.", HttpStatus.CONFLICT);
    }

    @GetMapping("/fetch/{chatRoomId}/{sessionId}")
    public ResponseEntity<List<Message>> fetchChatRoom(@PathVariable Long chatRoomId, @PathVariable String sessionId) {
        List<Message> messageList = chatService.fetchChatRoomBySessionId(sessionId, chatRoomId);
        if (messageList != null)
            return new ResponseEntity<>(messageList, HttpStatus.OK);
        return new ResponseEntity<>(null, HttpStatus.FORBIDDEN);
    }

    @PostMapping("/create/{chatName}/{sessionId}")
    public ResponseEntity<String> createNewChat(@PathVariable String chatName, @RequestBody int[] participants, @PathVariable String sessionId) {
        if (this.loginService.getUserBySessionID(sessionId) == null)
            return new ResponseEntity<>("Session abgelaufen", HttpStatus.I_AM_A_TEAPOT);
        if (this.chatService.createChatRoom(chatName, participants, sessionId))
            return new ResponseEntity<>("Chatroom erstellt", HttpStatus.OK);
        return new ResponseEntity<>("Chatroom konnte nicht erstellt werden", HttpStatus.I_AM_A_TEAPOT);
    }

    @PostMapping("/editMessage/{messageId}")
    public ResponseEntity<String> editMessage(@PathVariable Long messageId, @RequestParam String sessionId, @RequestParam String newMessage) {
        Message message = messageRepository.findById(messageId).orElse(null);
        if (message != null && message.isRead()) {
            return new ResponseEntity<>("Das Bearbeiten der Nachricht ist nicht möglich, da der Empfänger diese schon gelesen hat.", HttpStatus.BAD_REQUEST);
        }
        if (this.chatService.editMessage(messageId, sessionId, newMessage))
            return new ResponseEntity<>("Nachricht bearbeitet", HttpStatus.OK);
        return new ResponseEntity<>("Etwas ist schief gelaufen", HttpStatus.CONFLICT);
    }

    @PostMapping("/deleteMessage/{messageId}")
    public ResponseEntity<String> deleteMessage(@PathVariable Long messageId, @RequestParam String sessionId) {
        Message message = messageRepository.findById(messageId).orElse(null);
        if (message != null && message.isRead())
            return new ResponseEntity<>("Nachricht konnte nicht gelöscht werden, da der Empfänger diese schon gelesen hat.", HttpStatus.BAD_REQUEST);
        if (this.chatService.deleteMessage(messageId, sessionId))
            return new ResponseEntity<>("Nachricht gelöscht.", HttpStatus.OK);
        return new ResponseEntity<>("Etwas ist schief gelaufen.", HttpStatus.CONFLICT);
    }

    @PostMapping("/addUser")
    public void addUserToChatRoom(@RequestParam Long chatRoomId, @RequestParam int userId) {
        chatService.addUserToChatRoom(chatRoomId, userId);
    }

}
