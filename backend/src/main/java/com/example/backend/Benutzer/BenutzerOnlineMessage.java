package com.example.backend.Benutzer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;

@Getter
public class BenutzerOnlineMessage {

    public BenutzerOnlineMessageType type;
    public String content;

    BenutzerOnlineMessage(BenutzerOnlineMessageType type, String content) {
        this.type = type;
        this.content = content;
    }

    public BenutzerOnlineMessage() {
    }

    public String asJSON() throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(this);
    }

}
