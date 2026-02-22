package com.oddfar.campus.framework.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

import javax.websocket.HandshakeResponse;
import javax.websocket.server.HandshakeRequest;
import javax.websocket.server.ServerEndpointConfig;
import java.util.Arrays;
import java.util.List;


@Configuration
@EnableWebSocket
public class WebSocketConfig{
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    // WebSocket 跨域配置
    public static class WebSocketConfigurator extends ServerEndpointConfig.Configurator {
        @Override
        public void modifyHandshake(ServerEndpointConfig config,
                                    HandshakeRequest request,
                                    HandshakeResponse response) {
            // 允许跨域来源
            List<String> allowedOrigins = Arrays.asList(
                "http://localhost:8080",
                "http://127.0.0.1:8080",
                "http://localhost:3000",
                "*"
            );

            response.getHeaders().put("Access-Control-Allow-Origin", allowedOrigins);
            response.getHeaders().put("Access-Control-Allow-Credentials",
                    Arrays.asList("true"));
            response.getHeaders().put("Access-Control-Allow-Headers",
                    Arrays.asList("Content-Type", "Authorization"));
            response.getHeaders().put("Access-Control-Allow-Methods",
                    Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        }
    }
}
