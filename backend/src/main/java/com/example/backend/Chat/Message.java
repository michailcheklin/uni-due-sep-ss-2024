package com.example.backend.Chat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long messageId;

    private Long senderId;

    private Long chatRoomId;

    private String message;

    private String email;

    private String firstName;

    private boolean read = false;

    private Date time;

    public Message(Long senderId, Long chatRoomId, String message){
        this.senderId = senderId;
        this.chatRoomId = chatRoomId;
        this.message = message;
    }

    public Message(){}

}

