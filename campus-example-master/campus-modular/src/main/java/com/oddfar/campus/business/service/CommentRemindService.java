package com.oddfar.campus.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oddfar.campus.business.domain.dto.CommentRemindDTO;
import com.oddfar.campus.business.domain.entity.CommentRemindEntity;
import com.oddfar.campus.business.domain.vo.CommentRemindVO;
import java.util.List;

/**
 * 评论提醒Service接口
 */
public interface CommentRemindService extends IService<CommentRemindEntity> {
    
    /**
     * 发送评论提醒
     * @param req 评论提醒请求DTO
     * @return 评论提醒VO
     */
    CommentRemindVO sendCommentRemind(CommentRemindDTO req);
    
    /**
     * 获取用户未读评论提醒数量
     * @param userId 用户ID
     * @return 未读提醒数量
     */
    Long getUnreadCommentRemindCount(Long userId);
    
    /**
     * 获取用户的评论提醒列表
     * @param userId 用户ID
     * @return 评论提醒列表
     */
    List<CommentRemindVO> getCommentRemindList(Long userId);
    
    /**
     * 标记评论提醒为已读
     * @param remindId 提醒ID
     * @return 操作结果
     */
    boolean markAsRead(Long remindId);
    
    /**
     * 标记所有评论提醒为已读
     * @param userId 用户ID
     * @return 操作结果
     */
    boolean markAllAsRead(Long userId);
    
    /**
     * 清除所有评论提醒
     * @param userId 用户ID
     * @return 操作结果
     */
    boolean clearAllCommentReminds(Long userId);
}