package com.oddfar.campus.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oddfar.campus.business.domain.dto.EyeRemindDTO;
import com.oddfar.campus.business.domain.entity.EyeRemindEntity;
import com.oddfar.campus.business.domain.vo.EyeRemindVO;

import java.util.List;

/**
 * 插眼提醒服务接口
 */
public interface EyeRemindService extends IService<EyeRemindEntity> {
    
    /**
     * 发送插眼提醒
     * @param req 插眼提醒请求
     * @return 提醒VO对象
     */
    EyeRemindVO sendEyeRemind(EyeRemindDTO req);
    
    /**
     * 验证用户是否有权限发送提醒
     * @param userId 用户ID
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 是否有权限
     */
    boolean validateSendPermission(Long userId, Integer targetType, Long targetId);
    
    /**
     * 获取用户未读插眼提醒数量
     * @param userId 用户ID
     * @return 未读数量
     */
    Long getUnreadEyeRemindCount(Long userId);
    
    /**
     * 获取用户的插眼提醒列表
     * @param userId 用户ID
     * @return 提醒列表
     */
    List<EyeRemindVO> getEyeRemindList(Long userId);
    
    /**
     * 标记插眼提醒为已读
     * @param remindId 提醒ID
     * @return 是否成功
     */
    boolean markAsRead(Long remindId);
    
    /**
     * 标记所有插眼提醒为已读
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean markAllAsRead(Long userId);
    
    /**
     * 清除所有插眼提醒
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean clearAllEyeReminds(Long userId);
}