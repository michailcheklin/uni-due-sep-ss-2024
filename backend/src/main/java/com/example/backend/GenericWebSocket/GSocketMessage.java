package com.example.backend.GenericWebSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GSocketMessage {
     public GSocketMessageType type;
     public String content;

    public GSocketMessage(GSocketMessageType type, String content) {
        this.type = type;
        this.content = content;
    }

    public GSocketMessage() {
    }

    public String asJSON() throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(this);
    }
}
