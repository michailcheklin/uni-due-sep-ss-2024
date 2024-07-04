package com.example.backend.Livestream;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.example.backend.Duell.DuellMessage;
import com.fasterxml.jackson.databind.ObjectMapper;

@Controller
public class LivestreamSocketHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> idToActiveSession = new HashMap<>();
    LivestreamService livestreamService;

    public LivestreamSocketHandler(LivestreamService livestreamService) {
        this.livestreamService = livestreamService;
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        System.out.println("Disconnected on session " + session.getId() + " with close status " + status);
        try {
            idToActiveSession.remove(session.getId()).close();
            livestreamService.removeViewer(session.getId(), Long.valueOf((String) session.getAttributes().get("duellId")));
        } catch (Exception e) {
            System.out.println("Exception while removing session " + session.getId());
        }
        super.afterConnectionClosed(session, status);

    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println(
                "LivestreamConnection established for stream " + (String) session.getAttributes().get("duellId"));
        idToActiveSession.put(session.getId(), session);
        livestreamService.addViewer(session.getId(), Long.valueOf((String) session.getAttributes().get("duellId")));
        super.afterConnectionEstablished(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        session.sendMessage(new TextMessage("This socket is not accepting any messages!"));
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    public void sendMessage(String sessionId, String message) {
        System.out.println("Sending message over LivestreamSocket: " + message);
        try {
            this.idToActiveSession.get(sessionId).sendMessage(new TextMessage(message));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return;
    }

    public void sendMessage(String sessionId, DuellMessage duellMessage) {
        System.out.println("Sending message over LivestreamSocket: " + duellMessage.content);
        try {
            String msg = new ObjectMapper().writeValueAsString(duellMessage);
            this.idToActiveSession.get(sessionId).sendMessage(new TextMessage(msg));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return;
    }

}
