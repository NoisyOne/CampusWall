package com.oddfar.campus.business.service;

import java.util.List;

import com.oddfar.campus.business.domain.dto.UserOnlineStatusDTO;

public interface UserOnlineStatusService {

    /**
     * 获取所有在线用户
     * @return 在线用户列表
     */
    List<UserOnlineStatusDTO> getAllOnlineUsers();
    
    /**
     * 用户上线
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean userOnline(Long userId);
    
    /**
     * 用户离线
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean userOffline(Long userId);
    
    /**
     * 获取用户在线状态
     * @param userId 用户ID
     * @return 在线状态DTO
     */
    UserOnlineStatusDTO getUserOnlineStatus(Long userId);
    
    /**
     * 检查用户是否在线
     * @param userId 用户ID
     * @return 是否在线
     */
    boolean isUserOnline(Long userId);

    /**
     * 更新用户在线状态
     * @param userId 用户ID
     * @param status 在线状态
     * @return 是否成功
     */
    boolean updateStatus(Long userId, Integer status);

}