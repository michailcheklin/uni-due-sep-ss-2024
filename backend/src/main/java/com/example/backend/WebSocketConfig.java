package com.example.backend;

import com.example.backend.Duell.DuellMessageHandler;
import com.example.backend.Duell.DuellService;
import com.example.backend.GenericWebSocket.GSocketHandler;
import com.example.backend.GenericWebSocket.GSocketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final DuellService duellService;
    private final GSocketService gSocketService;

    @Autowired
    public WebSocketConfig(DuellService duellService, GSocketService gSocketService) {
        this.duellService = duellService;
        this.gSocketService = gSocketService;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Hier können neue Endpunkte für Websockets registriert werden
        registry.addHandler(messageHandlerDuell(), "/duell/socket").setAllowedOrigins("*");
        registry.addHandler(messageHandlerWebSocket(), "/socket").setAllowedOrigins("*");
    }

    // Zu jedem Endpoint muss ein neuer BEAN implementiert werden. Das (name = "") kann prinzipiell weggelassen werden, ist nur für Cyclic-Dependency-Injection notwendig
    @Bean(name = "messageHandlerDuell")
    DuellMessageHandler messageHandlerDuell() {
        return new DuellMessageHandler(this.duellService);
    }

    @Bean(name = "GHandler")
    GSocketHandler messageHandlerWebSocket() {
        return new GSocketHandler(this.gSocketService);
    }
}
