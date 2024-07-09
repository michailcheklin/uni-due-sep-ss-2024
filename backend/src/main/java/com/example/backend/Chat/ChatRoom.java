package com.example.backend.Chat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;

@Entity
@Getter
@Setter
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chatRoomId;

    private String chatName;

    private int[] participantList;

    public boolean isUserIdPresent(int userId) {
        for (int i = 0; i < participantList.length; i++) {
            if (participantList[i] == userId) {
                return true;
            }
        }
        return false;
    }

    public void addUser(int userId) {
        if (!isUserIdPresent(userId)) {
            int[] newParticipantList = Arrays.copyOf(participantList, participantList.length + 1);
            newParticipantList[participantList.length] = userId;
            participantList = newParticipantList;
        }
    }
    public void addUser(int userId) {
        if (!isUserIdPresent(userId)) {
            int[] newParticipantList = Arrays.copyOf(participantList, participantList.length + 1);
            newParticipantList[participantList.length] = userId;
            participantList = newParticipantList;
        }
    }

}
