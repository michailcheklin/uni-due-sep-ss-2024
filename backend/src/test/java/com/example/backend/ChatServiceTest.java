package com.example.backend;


import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Service;
import com.example.backend.Chat.ChatService;

import com.example.backend.Chat.Message;
import com.example.backend.Chat.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    @Mock
    private Benutzer_Service loginService;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private ChatService chatService;

    @Test
    public void testEditMessage_UserNotFound() {
        when(loginService.getUserBySessionID("invalidSessionId")).thenReturn(null);

        boolean result = chatService.editMessage(1L, "invalidSessionId", "New message");

        assertFalse(result);
        verify(loginService, times(1)).getUserBySessionID("invalidSessionId");
        verifyNoInteractions(messageRepository);
    }




}
