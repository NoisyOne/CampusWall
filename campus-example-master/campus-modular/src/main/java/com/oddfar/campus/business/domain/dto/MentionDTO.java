package com.oddfar.campus.business.domain.dto;

import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class MentionDTO{
    @NotNull(message = "发送者ID不能为空")
    private Long senderId;

    @NotNull(message = "发送者姓名不能为空")
    private String senderName;

    private String senderAvatar;

    @NotNull(message = "接收者ID不能为空")
    private Long receiverId;

    @NotNull(message = "接收者姓名不能为空")
    private String receiverName;

    @NotNull(message = "内容类型不能为空")
    private String contentType;

    @NotNull(message = "消息类型不能为空")
    private String messageType;

    @NotNull(message = "内容ID不能为空")
    private Long contentId;

    private Long commentId;

    private String content;
}
