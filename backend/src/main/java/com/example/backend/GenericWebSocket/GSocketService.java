package com.example.backend.GenericWebSocket;

import lombok.Getter;
import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Service;
import com.example.backend.Decks.Deck_Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class GSocketService {

    @Getter
    private final BiMap<Long, String> userIdToSessionId = HashBiMap.create();


    GSocketHandler gSocketHandler;

    @Autowired
    private Benutzer_Service benutzer_Service;

    @Autowired
    private Deck_Service deck_Service;

    public GSocketService(@Lazy @Qualifier("GHandler") GSocketHandler gSocketHandler) {
        this.gSocketHandler = gSocketHandler;
    }
//DUELL HERAUSFORDERUNGEN

    public boolean sendDuellRequest(long requesterID, long challengedID) {
        String sessionID = userIdToSessionId.get(challengedID);
        System.out.println("Requester " + requesterID + " - Challenged " + challengedID);
        if (sessionID == null) {
            System.out.println("sessionfalsch");
            return false;
        }
        if (deck_Service.userDecks(requesterID).size() == 0 || deck_Service.userDecks(challengedID).size() == 0) {
            System.out.println("Deck");
            return false;
        }
        System.out.println("Alles richtig");
        Benutzer user = benutzer_Service.findeBenutzerById(requesterID);
        try {
            gSocketHandler.sendMessage(sessionID, new GSocketMessage(GSocketMessageType.DUELL_REQUEST, new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(user)));
        } catch (JsonProcessingException e) {
            System.out.println(e.getMessage());
        }
        return true;
    }


    public void onHello(String id, String content) {
        System.out.println(id + content);
        userIdToSessionId.put(Long.valueOf(content), id);
    }

    public void sendMessage(long userID, GSocketMessage gSocketMessage) {
        System.out.println("Sending " + gSocketMessage.content + " to " + userID);
        this.gSocketHandler.sendMessage(userIdToSessionId.get(userID), gSocketMessage);
    }
}
