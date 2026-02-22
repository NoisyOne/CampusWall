package com.oddfar.campus.business.task;

import com.oddfar.campus.business.service.UserOnlineStatusService;
import com.oddfar.campus.common.core.RedisCache;

import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UserOnlineStatusTask {
    
    @Autowired
    private RedisCache redisCache;
    
    @Autowired
    private UserOnlineStatusService userOnlineStatusService;
    
    /**
     * 定时清理过期的在线状态（每5分钟执行一次）
     */
    @Scheduled(fixedRate = 300000)
    public void cleanExpiredOnlineStatus() {
        // 这里可以添加清理逻辑
        // 比如检查Redis中过期的在线状态，并更新数据库
        // 获取所有在线用户
        Collection<String> onlineUserIds = redisCache.keys("user_online:*");
        // 遍历在线用户，检查是否过期
        for (String key : onlineUserIds) {
            // 检查是否过期
            if (redisCache.getExpire(key) < 0) {
                // 从键名中提取用户ID
                String userIdStr = key.substring("user_online:".length());
                try {
                    Long userId = Long.valueOf(userIdStr);
                    // 过期，更新数据库
                    userOnlineStatusService.updateStatus(userId, 0);
                } catch (NumberFormatException e) {
                    // 如果无法解析用户ID，则忽略
                }
            }
        }
    }
}