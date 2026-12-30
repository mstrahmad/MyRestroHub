package com.smartresto.gateway.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class LanOrderBroadcaster {

    @MessageMapping("/broadcast-order")
    @SendTo("/topic/orders")
    public Map<String, Object> broadcastOrderEvent(Map<String, Object> orderPacket) {
        orderPacket.put("lanGatewayProcessedAt", System.currentTimeMillis());
        return orderPacket;
    }
}