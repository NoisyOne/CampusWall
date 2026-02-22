package com.oddfar.campus.business.service.impl;

import com.oddfar.campus.business.domain.dto.UserOnlineStatusDTO;
import com.oddfar.campus.business.service.UserOnlineStatusService;
import com.oddfar.campus.common.core.RedisCache;
import com.oddfar.campus.common.domain.entity.SysUserEntity;
import com.oddfar.campus.framework.service.SysUserService;
import com.oddfar.campus.framework.websocket.WebSocketServer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UserOnlineStatusServiceImpl implements UserOnlineStatusService {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private SysUserService sysUserService;

    private static final String ONLINE_STATUS_KEY = "user:online:status:";
    private static final String ONLINE_USERS_KEY = "user:online:users";
    private static final int ONLINE_EXPIRE_TIME = 30; // 30分钟超时

    @Override
    public boolean userOnline(Long userId) {
        try {
            // 1. 更新数据库中的在线状态
            SysUserEntity user = sysUserService.selectUserById(userId);
            if (user != null) {
                user.setOnlineStatus(1);
                user.setLastOnlineTime(new Date());
                sysUserService.updateUserProfile(user);
            }
            

            /*// 2. 在Redis中设置在线状态
            String statusKey = ONLINE_STATUS_KEY + userId;
            redisCache.setCacheObject(statusKey, userId, ONLINE_EXPIRE_TIME, TimeUnit.MINUTES);

            // 3. 添加到在线用户集合
            Set<Long> onlineUsers = redisCache.getCacheSet(ONLINE_USERS_KEY);
            if (onlineUsers == null) {
                onlineUsers = new HashSet<>();
            }
            onlineUsers.add(userId);
            redisCache.setCacheSet(ONLINE_USERS_KEY, onlineUsers);

            // 4. 发送WebSocket消息通知其他用户
            //sendOnlineNotification(userId);*/

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean userOffline(Long userId) {
        try {
            // 1. 更新数据库中的离线状态
            SysUserEntity user = sysUserService.selectUserById(userId);
            if (user != null) {
                user.setOnlineStatus(0);
                user.setLastOfflineTime(new Date());
                sysUserService.updateUserProfile(user);
            }

            // 2. 从Redis中删除在线状态
            String statusKey = ONLINE_STATUS_KEY + userId;
            redisCache.deleteObject(statusKey);

            // 3. 从在线用户集合中移除
            Set<Long> onlineUsers = redisCache.getCacheSet(ONLINE_USERS_KEY);
            if (onlineUsers != null) {
                onlineUsers.remove(userId);
                redisCache.setCacheSet(ONLINE_USERS_KEY, onlineUsers);
            }

            // 4. 发送WebSocket消息通知其他用户
            sendOfflineNotification(userId);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public UserOnlineStatusDTO getUserOnlineStatus(Long userId) {
        UserOnlineStatusDTO dto = new UserOnlineStatusDTO();
        dto.setUserId(userId);

        // 检查Redis中的在线状态
        String statusKey = ONLINE_STATUS_KEY + userId;
        Object status = redisCache.getCacheObject(statusKey);
        boolean isOnline = status != null;

        dto.setOnlineStatus(isOnline ? 1 : 0);

        // 获取用户信息
        SysUserEntity user = sysUserService.selectUserById(userId);
        if (user != null) {
            dto.setUserName(user.getUserName());
            dto.setNickName(user.getNickName());
            dto.setAvatar(user.getAvatar());

            if (user.getLastOnlineTime() != null) {
                dto.setLastOnlineTime(user.getLastOnlineTime().toString());
            }
            if (user.getLastOfflineTime() != null) {
                dto.setLastOfflineTime(user.getLastOfflineTime().toString());
            }
        }

        return dto;
    }

    @Override
    public boolean isUserOnline(Long userId) {
        String statusKey = ONLINE_STATUS_KEY + userId;
        return redisCache.getCacheObject(statusKey) != null;
    }

    /**
     * 发送用户上线通知
     */
    private void sendOnlineNotification(Long userId) {
        // 通过WebSocket发送上线通知
        WebSocketServer.sendMessageToAll("USER_ONLINE:" + userId);
    }

    /**
     * 发送用户离线通知
     */
    private void sendOfflineNotification(Long userId) {
        // 通过WebSocket发送离线通知
        WebSocketServer.sendMessageToAll("USER_OFFLINE:" + userId);
    }

    @Override
    public boolean updateStatus(Long userId, Integer status) {
        try {
            // 1. 更新数据库中的在线状态
            SysUserEntity user = sysUserService.selectUserById(userId);
            if (user != null) {
                user.setOnlineStatus(status);
                sysUserService.updateUserProfile(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public List<UserOnlineStatusDTO> getAllOnlineUsers() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllOnlineUsers'");
    }
}
