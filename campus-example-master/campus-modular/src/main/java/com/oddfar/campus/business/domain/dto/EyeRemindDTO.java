package com.oddfar.campus.business.domain.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 插眼提醒DTO
 * 用于接收用户发送的插眼提醒请求
 */
@Data
public class EyeRemindDTO {
    
    @NotNull(message = "发送者ID不能为空")
    private Long senderId;

    @NotBlank(message = "发送者姓名不能为空")
    private String senderName;

    @NotNull(message = "目标类型不能为空")
    private Integer targetType; // 1-帖子 2-评论

    @NotNull(message = "目标ID不能为空")
    private Long targetId;

    @NotBlank(message = "提醒内容不能为空")
    private String content;

    private String linkUrl; // 后续内容链接
    
    private String senderAvatar; // 发送者头像
}