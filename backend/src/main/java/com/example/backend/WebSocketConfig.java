package com.example.backend;

import com.example.backend.Duell.DuellMessageHandler;
import com.example.backend.Duell.DuellService;
import com.example.backend.GenericWebSocket.GSocketHandler;
import com.example.backend.GenericWebSocket.GSocketService;
import com.example.backend.Livestream.LivestreamService;
import com.example.backend.Livestream.LivestreamSocketHandler;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final DuellService duellService;
    private final GSocketService gSocketService;
    private final LivestreamService livestreamService;

    @Autowired
    public WebSocketConfig(DuellService duellService, GSocketService gSocketService,
            LivestreamService livestreamService) {
        this.duellService = duellService;
        this.gSocketService = gSocketService;
        this.livestreamService = livestreamService;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Hier können neue Endpunkte für Websockets registriert werden
        registry.addHandler(messageHandlerDuell(), "/duell/socket").setAllowedOrigins("*");
        registry.addHandler(messageHandlerWebSocket(), "/socket").setAllowedOrigins("*");
        registry.addHandler(livestreamHandler(), "/livestream/*").addInterceptors(livestreamInterceptor())
                .setAllowedOrigins("*");
    }

    // Der Quatsch hier ist notwendig, um diesen * im path vom Handler aufzulösen
    private HandshakeInterceptor livestreamInterceptor() {
        return new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                    WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
                String path = request.getURI().getPath();
                String duellId = path.substring(path.lastIndexOf('/') + 1);
                attributes.put("duellId", duellId);
                return true;
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                    WebSocketHandler wsHandler, Exception exception) {
                return;
            }
        };
    }

    // Zu jedem Endpoint muss ein neuer BEAN implementiert werden. Das (name = "")
    // kann prinzipiell weggelassen werden, ist nur für Cyclic-Dependency-Injection
    // notwendig
    @Bean(name = "messageHandlerDuell")
    DuellMessageHandler messageHandlerDuell() {
        return new DuellMessageHandler(this.duellService);
    }

    @Bean(name = "GHandler")
    GSocketHandler messageHandlerWebSocket() {
        return new GSocketHandler(this.gSocketService);
    }

    @Bean(name = "LivestreamHandler")
    LivestreamSocketHandler livestreamHandler() {
        return new LivestreamSocketHandler(this.livestreamService);
    }
}
