package com.kvmconnect.server.config;

import com.kvmconnect.server.streaming.ScreenStreamHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final ScreenStreamHandler screenStreamHandler;

    public WebSocketConfig(ScreenStreamHandler screenStreamHandler) {
        this.screenStreamHandler = screenStreamHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(screenStreamHandler, "/ws/screen").setAllowedOrigins("*");
    }
}
