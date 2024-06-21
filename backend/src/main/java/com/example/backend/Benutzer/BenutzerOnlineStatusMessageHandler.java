package com.example.backend.Benutzer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class BenutzerOnlineStatusMessageHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> idToActiveSession = new HashMap<>();

    private final Benutzer_Service benutzerService;

    @Autowired
    public BenutzerOnlineStatusMessageHandler(Benutzer_Service benutzerService) {
        System.out.println("Neuer BenutzerOnlineStatusMessageHandler: BenutzerService an neuen BenutzerOnlineStatusMessageHandler angebunden");
        this.benutzerService = benutzerService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("Connected with BenutzerOnlineStatusMessageHandler: Session-ID: " + session.getId());
        idToActiveSession.put(session.getId(), session);
        this.sendMessage(session, new BenutzerOnlineMessage(BenutzerOnlineMessageType.CONNECTED, session.getId()));
        super.afterConnectionEstablished(session);

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        System.out.println("Disconnected with BenutzerOnlineStatusMessageHandler: Session-ID: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        session.sendMessage(new TextMessage("Response message"));
        System.out.println("BenutzerOnlineStatusMessageHandler: Message handled: " + payload);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("BenutzerOnlineStatusMessageHandler: Error in session " + session.getId() + ": " + exception.getMessage());
        session.close(CloseStatus.SERVER_ERROR);
    }

    /*
    public void sendMessage(String sessionID, BenutzerOnlineMessage message) {
        WebSocketSession session = this.idToActiveSession.get(sessionID);
        if (session == null) {
            System.out.println("BenutzerOnlineStatusMessageHandler: Session " + sessionID + " has no active user");
            return;
        }
        if (session.isOpen()) {
            try {
                System.out.println("BenutzerOnlineStatusMessageHandler: Sending message: " + message.asJSON());
                session.sendMessage(new TextMessage(message.asJSON()));
            } catch (IOException e) {
                System.out.println("BenutzerOnlineStatusMessageHandler: Exception while sending BenutzerOnlineStatusMessage to session " + session.getId() + "\n" + e);
            }

        }
    }
    */


    public void sendMessage(WebSocketSession session, BenutzerOnlineMessage message) {
        if (session.isOpen()) {
            try {
                System.out.println("BenutzerOnlineStatusMessageHandler: Sending message: " + message.asJSON());
                session.sendMessage(new TextMessage(message.asJSON()));
            } catch (IOException e) {
                System.out.println("BenutzerOnlineStatusMessageHandler: Exception while sending BenutzerOnlineStatusMessage to session " + session.getId() + "\n" + e);
            }
        }
    }




}
