package com.ibardo77.chatApp.server.config;


import com.ibardo77.chatApp.server.handler.ChatWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
//spring'e websocket desteği kullanacağını söyler.
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ChatWebSocketHandler chatWebSocketHandler;

    public WebSocketConfig(ChatWebSocketHandler chatWebSocketHandler) {
        this.chatWebSocketHandler = chatWebSocketHandler;
    }


    //registerWebSocketHandler-> hangi endpoint'in WebSocket ile çalışacağını belirtir.
    // /ws/chat -> websocket bağlantı adresidir. (React buraya bağlanacak).
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
                .addHandler(chatWebSocketHandler, "ws/chat")
                .setAllowedOrigins("*");
    }
}
