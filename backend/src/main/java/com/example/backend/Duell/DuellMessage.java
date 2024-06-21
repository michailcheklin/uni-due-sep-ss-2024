package com.example.backend.Duell;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DuellMessage {
    public DuellMessageType type;
    public String content;

    DuellMessage(DuellMessageType type, String content) {
        this.type = type;
        this.content = content;
    }

    public DuellMessage() {
    }

    public String asJSON() throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(this);
    }
}
