package com.oddfar.campus.business.domain.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 评论提醒DTO
 * 用于接收用户发送的评论提醒请求
 */
@Data
public class CommentRemindDTO {
    
    @NotNull(message = "发送者ID不能为空")
    private Long senderId;

    @NotBlank(message = "发送者姓名不能为空")
    private String senderName;

    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    @NotNull(message = "父评论ID不能为空")
    private Long parentCommentId;

    @NotNull(message = "原帖ID不能为空")
    private Long contentId;

    @NotBlank(message = "提醒内容不能为空")
    private String content;
    
    private String senderAvatar; // 发送者头像
}