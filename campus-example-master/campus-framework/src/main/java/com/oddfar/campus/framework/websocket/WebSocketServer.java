package com.oddfar.campus.framework.websocket;

import com.oddfar.campus.framework.config.WebSocketConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.alibaba.fastjson2.JSON;

import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.utils.StringUtils;

@ServerEndpoint(value="/ws/{userId}",configurator = WebSocketConfig.WebSocketConfigurator.class)
@Component
public class WebSocketServer {

    private static final Logger log = LoggerFactory.getLogger(WebSocketServer.class);

    /**
     * 当前在线连接数
     */
    private static AtomicInteger onlineCount = new AtomicInteger(0);

    /**
     * 存放所有在线的客户端
     */
    private static ConcurrentHashMap<String, WebSocketServer> clients = new ConcurrentHashMap<>();

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;

    /**
     * 接收userId
     */
    private String userId = "";

    @Anonymous
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        log.info("收到WebSocket连接请求，userId: " + userId + "，sessionId: " + session.getId());
        this.session = session;
        this.userId = userId;

        if (clients.containsKey(userId)) {
            // 如果用户已连接，先移除旧连接
            try {
                clients.get(userId).session.close();
            } catch (IOException e) {
                log.error("关闭旧连接失败: " + userId, e);
            }
            clients.remove(userId);
            clients.put(userId, this);
        } else {
            clients.put(userId, this);
            addOnlineCount();
        }

        log.info("用户连接:" + userId + ",当前在线人数为:" + getOnlineCount());

        try {
            // 创建消息对象
            Map<String, String> message = new HashMap<>();
            message.put("type", "system");
            message.put("content", "连接成功");

            // 转换为JSON字符串
            String jsonMessage = new ObjectMapper().writeValueAsString(message);
            sendMessage(jsonMessage);
        } catch (IOException e) {
            log.error("用户:" + userId + ",网络异常!!!!!!");
        }
    }

    @OnClose
    public void onClose() {
        if (clients.containsKey(userId)) {
            clients.remove(userId);
            subOnlineCount();
        }
        log.info("用户退出:" + userId + ",当前在线人数为:" + getOnlineCount());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("用户消息:" + userId + ",报文:" + message);

        // 可以在这里处理接收到的消息
        if (StringUtils.isNotEmpty(message)) {
            try {
                // 解析消息
                // 这里可以根据消息类型进行不同的处理
                sendMessage("收到消息: " + message);
            } catch (IOException e) {
                log.error("发送消息失败", e);
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("用户错误:" + this.userId + ",原因:" + error.getMessage());
        error.printStackTrace();
        // 发生错误时移除客户端
        if (clients.containsKey(this.userId)) {
            clients.remove(this.userId);
            subOnlineCount();
        }
    }

    /**
     * 实现服务器主动推送
     */
    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
    }

    /**
     * 发送自定义消息
     * 不管用户是否在线都记录日志，但只有在线用户才能收到实时消息
     */
    public static void sendInfo(String message, String userId) throws IOException {
        log.info("发送消息到:" + userId + "，报文:" + message);
        if (StringUtils.isNotEmpty(userId) && clients.containsKey(userId)) {
            // 用户在线，发送实时消息
            clients.get(userId).sendMessage(message);
            log.info("消息已发送给在线用户:" + userId);
        } else {
            // 用户不在线，只记录日志
            log.info("用户" + userId + "当前不在线，消息已记录但未实时发送");
        }
    }

    /**
     * 群发自定义消息
     */
    public static void sendMessageToAll(String message) {
        log.info("群发消息，报文:" + message);
        clients.forEach((userId, client) -> {
            try {
                client.sendMessage(message);
            } catch (IOException e) {
                log.error("发送消息失败", e);
            }
        });
    }

    /**
     * 群发自定义消息（排除指定用户）
     */
    public static void sendMessageToAllExcept(String message, String excludeUserId) {
        log.info("群发消息（排除用户:" + excludeUserId + "），报文:" + message);
        clients.forEach((userId, client) -> {
            if (!userId.equals(excludeUserId)) {
                try {
                    client.sendMessage(message);
                } catch (IOException e) {
                    log.error("发送消息失败", e);
                }
            }
        });
    }

    /**
     * 发送@消息通知
     *
     * @param mentionVO @消息内容
     * @param receiverId 接收者ID
     * @throws IOException
     */
    public static void sendMentionNotification(Object mentionVO, String receiverId) throws IOException {
        // 构造消息对象
        Map<String, Object> messageObject = new HashMap<>();
        messageObject.put("type", "mention");
        messageObject.put("data", mentionVO);

        // 将消息对象转换为JSON字符串
        String message = JSON.toJSONString(messageObject);

        // 发送消息给指定用户
        sendInfo(message, receiverId);
    }

    /**
     * 发送插眼提醒通知
     *
     * @param eyeRemindVO 插眼提醒内容
     * @param receiverId 接收者ID
     * @throws IOException
     */
    public static void sendEyeRemindNotification(Object eyeRemindVO, String receiverId) throws IOException {
        // 构造消息对象
        Map<String, Object> messageObject = new HashMap<>();
        messageObject.put("type", "eye_remind");
        messageObject.put("data", eyeRemindVO);

        // 将消息对象转换为JSON字符串
        String message = JSON.toJSONString(messageObject);

        // 发送消息给指定用户
        sendInfo(message, receiverId);
    }

    public static synchronized AtomicInteger getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        WebSocketServer.onlineCount.incrementAndGet();
    }

    public static synchronized void subOnlineCount() {
        WebSocketServer.onlineCount.decrementAndGet();
    }

    /**
     * 获取在线用户列表
     */
    public static ConcurrentHashMap<String, WebSocketServer> getClients() {
        return clients;
    }
}
