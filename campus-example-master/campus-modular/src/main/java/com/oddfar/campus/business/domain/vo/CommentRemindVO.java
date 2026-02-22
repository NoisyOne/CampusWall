package com.oddfar.campus.business.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 评论提醒VO
 * 用于返回评论提醒相关信息
 */
@Data
public class CommentRemindVO {
    
    private Long remindId;
    
    private Long senderId;
    
    private String senderName;
    
    private String senderAvatar;
    
    private Long commentId;
    
    private Long parentCommentId;
    
    private Long contentId;
    
    private String content;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date createTime;
    
    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;
    
    // 相关内容信息
    private String postAuthorNickname; // 原帖作者昵称
    private String postContent; // 原帖内容
    private String postImageUrl; // 原帖图片URL
    private String commentAuthorNickname; // 评论作者昵称
    private String parentCommentContent; // 父评论内容
    private String parentCommentAuthorNickname; // 父评论作者昵称
}