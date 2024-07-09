package com.example.backend.Chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import com.example.backend.Benutzer.Benutzer_Service;
import com.example.backend.Benutzer.SessionRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ChatService {

    @Autowired
    private Benutzer_Repository userRepository;

    @Autowired
    public ChatRoomRepository chatRoomRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    public MessageRepository messageRepository;

    @Autowired
    public Benutzer_Service loginService;

    public ChatService(Benutzer_Service loginService) {
        this.loginService = loginService;
    }

    public List<Message> fetchChatRoomBySessionId(String sessionId, Long chatRoomId) {
        Benutzer user = loginService.getUserBySessionID(sessionId);
        if (user == null)
            return null;
        Optional<ChatRoom> chatRoom = chatRoomRepository.findById(chatRoomId);
        if (chatRoom.isEmpty())
            return null;
        List<Message> messageListFromChatRoom = messageRepository.findByChatRoomIdOrderByMessageId(chatRoomId);
        for (int i = 0; i < messageListFromChatRoom.size(); i++) {
            if (user.getId() != messageListFromChatRoom.get(i).getSenderId()) {
                Message message = messageListFromChatRoom.get(i);
                message.setRead(true);
                messageListFromChatRoom.get(i).setRead(true);
                messageRepository.save(message);
            }
        }
        return messageListFromChatRoom;
    }

    public boolean addNewMessage(String sessionId, Long chatRoomId, String message) {
        Benutzer user = loginService.getUserBySessionID(sessionId);
        if (user == null)
            return false;
        Optional<ChatRoom> chatRoom = chatRoomRepository.findById(chatRoomId);
        if (chatRoom.isEmpty())
            return false;
        if (chatRoom.get().isUserIdPresent(user.getId().intValue())) {
            Message msg = new Message();
            msg.setMessage(message);
            msg.setSenderId(user.getId());
            msg.setChatRoomId(chatRoomId);
            msg.setEmail(user.getEmail());
            msg.setFirstName(user.getVorname());
            msg.setTime(new Date());
            messageRepository.save(msg);
            return true;
        }
        return false;
    }

    public List<ChatRoom> getChatRooms(String sessionId) {
        if (loginService.getUserBySessionID(sessionId) == null)
            return null;
        int[] userChatRoomListIDS = loginService.getUserBySessionID(sessionId).getChatList();
        if (userChatRoomListIDS == null) {
            return new ArrayList<ChatRoom>();
        }
        List<ChatRoom> userChatRoomList = chatRoomRepository.findAll();
        for (int i = 0; i < userChatRoomList.size(); i++) {
            boolean deleteFromList = true;
            for (int j = 0; j < userChatRoomListIDS.length; j++) {
                if (!deleteFromList || userChatRoomListIDS[j] == userChatRoomList.get(i).getChatRoomId())
                    deleteFromList = false;
                else
                    continue;
            }
            if (deleteFromList) {
                userChatRoomList.remove(i);
                i--;
            }
        }
        for (int j = 0; j < userChatRoomList.size(); j++) {
            System.out.println(Arrays.toString(userChatRoomList.get(j).getParticipantList()));
        }
        return userChatRoomList;
    }

    public boolean editMessage(Long messageId, String sessionId, String newMessage) {
        Benutzer user = loginService.getUserBySessionID(sessionId);
        if (user == null)
            return false;
        Optional<Message> messageOptional = messageRepository.findById(messageId);
        if (messageOptional.isPresent()) {
            Message message = messageOptional.get();
            if (message.getSenderId() != user.getId() || message.isRead()) {
                return false;
            }
            message.setMessage(newMessage);
            messageRepository.save(message);
            return true;
        }
        return false;
    }

    public boolean deleteMessage(Long messageId, String sessionId) {
        Benutzer user = loginService.getUserBySessionID(sessionId);
        if (user == null)
            return false;
        Optional<Message> messageOptional = messageRepository.findById(messageId);
        Message message = messageOptional.get();
        if (message.getSenderId() != user.getId() || message.isRead()) {
            return false;
        }
        messageRepository.deleteById(messageId);
        return true;
    }

    public Integer createChatRoom(String chatName, int[] participants, String sessionId) {
        var accId = sessionRepository.findSessionsBySessionID(sessionId).getAccID();
        if (!userRepository.existsById(accId)) {
            return null;
        }
        for (int i = 0; i < participants.length; i++) {
            if (!userRepository.existsById((long) participants[i]))
                return null;
        }
        ChatRoom chatRoom = new ChatRoom();
        int creatorId = sessionRepository.findSessionsBySessionID(sessionId).getAccID().intValue();
        boolean addCreator = true;
        for (int i = 0; i < participants.length; i++) {
            if (participants[i] == creatorId)
                addCreator = false;
        }
        int[] participantsList = addCreator ? new int[participants.length + 1] : new int[participants.length];
        for (int i = 0; i < participants.length; i++) {
            participantsList[i] = participants[i];
        }
        if (addCreator)
            participantsList[participants.length] = creatorId;

        chatRoom.setChatName(chatName);
        chatRoom.setParticipantList(participantsList);
        chatRoomRepository.save(chatRoom);

        for (int i = 0; i < participantsList.length; i++) {
            Optional<Benutzer> user = Optional.ofNullable(userRepository.findById((long) participantsList[i]));
            int[] chatList = Optional.ofNullable(user.get().getChatList()).orElse(new int[0]);
            int[] updatedChatList = new int[chatList.length + 1];
            for (int j = 0; j < chatList.length; j++) {
                updatedChatList[j] = chatList[j];
            }
            updatedChatList[chatList.length] = chatRoom.getChatRoomId().intValue();
            user.get().setChatList(updatedChatList);
            userRepository.save(user.get());
        }
        return chatRoom.getChatRoomId().intValue();
    }

    public void addUserToChatRoom(Long chatRoomId, int userId) {
        Optional<ChatRoom> chatRoomOptional = chatRoomRepository.findById(chatRoomId);
        if (chatRoomOptional.isPresent()) {
            ChatRoom chatRoom = chatRoomOptional.get();
            chatRoom.addUser(userId);
            chatRoomRepository.save(chatRoom);
        } else {
            throw new RuntimeException("Chat room not found");
        }
    }

}
