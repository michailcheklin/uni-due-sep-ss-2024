package com.example.backend.GenericWebSocket;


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

@Controller
public class GSocketHandler extends TextWebSocketHandler {
    private final Map<String, WebSocketSession> idToActiveSession = new HashMap<>();

    private final GSocketService gSocketService;

    @Autowired
    public GSocketHandler(GSocketService gSocketService) {
        this.gSocketService = gSocketService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("Connected on session " + session.getId());
        idToActiveSession.put(session.getId(), session);
        this.sendMessage(session, new GSocketMessage(GSocketMessageType.HELLO, session.getId()));
        super.afterConnectionEstablished(session);
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, TextMessage message) throws Exception {
        System.out.println("GSocketHandler received: " + message.getPayload());
        GSocketMessage gmsg = new ObjectMapper().readValue(message.getPayload(), GSocketMessage.class);
        switch (gmsg.type) {
            case DUELL_REQUEST:
                System.out.println("Duell Request erhalten");
                break;
            case HELLO:
                gSocketService.onHello(session.getId(), gmsg.content);
                break;
            default:
                System.out.println("Unknown message type: " + gmsg.type);
                break;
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

    public void sendMessage(String sessionID, GSocketMessage gSocketMessage) {
        WebSocketSession session = this.getSession(sessionID);
        if (session == null) {
            System.out.println("Session " + sessionID + " has no active session");
            return;
        }
        if (session.isOpen()) {
            try {
                System.out.println("Sending message: " + gSocketMessage.asJSON());
                session.sendMessage(new TextMessage(gSocketMessage.asJSON()));
            } catch (IOException e) {
                System.out.println("Exception while sending DuellMessage to session " + session.getId() + "\n" + e);
            }

        }
    }

    public void sendMessage(WebSocketSession session, GSocketMessage message) {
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
