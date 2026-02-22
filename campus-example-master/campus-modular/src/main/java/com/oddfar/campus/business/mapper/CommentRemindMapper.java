package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.CommentRemindEntity;
import com.oddfar.campus.business.domain.vo.CommentRemindVO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评论提醒Mapper接口
 */
public interface CommentRemindMapper extends BaseMapper<CommentRemindEntity> {
    
    /**
     * 查询用户未读评论提醒数量
     * @param userId 用户ID
     * @return 未读提醒数量
     */
    Long selectUnreadCount(@Param("userId") Long userId);
    
    /**
     * 查询用户的评论提醒列表
     * @param userId 用户ID
     * @return 评论提醒列表
     */
    List<CommentRemindVO> selectCommentRemindList(@Param("userId") Long userId);
    
    /**
     * 查询需要提醒的用户ID列表（帖子作者或被回复的评论作者）
     * @param commentId 评论ID
     * @param parentCommentId 父评论ID
     * @param contentId 原帖ID
     * @return 需要提醒的用户ID列表
     */
    List<Long> selectRemindUserIds(@Param("commentId") Long commentId, 
                                   @Param("parentCommentId") Long parentCommentId, 
                                   @Param("contentId") Long contentId);
}