package com.example.backend.Duell;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@Controller
public class DuellMessageHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> idToActiveSession = new HashMap<>();

    private final DuellService duellService;

    @Autowired
    public DuellMessageHandler(DuellService duellService) {
        this.duellService = duellService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("Connected on session " + session.getId());
        idToActiveSession.put(session.getId(), session);
        this.sendMessage(session, new DuellMessage(DuellMessageType.HELLO, session.getId()));
        super.afterConnectionEstablished(session);
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, TextMessage message) throws Exception {
        System.out.println("DuellMessageHandler received: " + message.getPayload());
        try {
            this.duellService.handleDuellMessage(new ObjectMapper().readValue(message.getPayload(), DuellMessage.class), session);
        } catch (NoSuchElementException e) {
            System.out.println("User session " + session.getId() + " has no active duell. The Repository returned " + e.getMessage());
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        System.out.println("Transport error" + exception.getMessage() + " on session " + session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, @NonNull CloseStatus closeStatus) throws Exception {
        System.out.println("Disconnected on session " + session.getId() + " with close status " + closeStatus);
        try {
            idToActiveSession.remove(session.getId()).close();
        } catch (Exception e) {
            System.out.println("Exception while removing session " + session.getId());
        }
        super.afterConnectionClosed(session, closeStatus);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    public WebSocketSession getSession(String id) {
        return idToActiveSession.get(id);
    }

    public void sendMessage(String sessionID, DuellMessage message) {
        WebSocketSession session = this.getSession(sessionID);
        if (session == null) {
            System.out.println("Session " + sessionID + " has no active duell");
            return;
        }
        if (session.isOpen()) {
            try {
                System.out.println("Sending message: " + message.asJSON());
                session.sendMessage(new TextMessage(message.asJSON()));
            } catch (IOException e) {
                System.out.println("Exception while sending DuellMessage to session " + session.getId() + "\n" + e);
            }

        }
    }

    public void sendMessage(WebSocketSession session, DuellMessage message) {
        if (session.isOpen()) {
            try {
                System.out.println("Sending message: " + message.asJSON());
                session.sendMessage(new TextMessage(message.asJSON()));
            } catch (IOException e) {
                System.out.println("Exception while sending DuellMessage to session " + session.getId() + "\n" + e);
            }
        }
    }
}
