package com.oddfar.campus.business.domain.vo;

import cn.hutool.core.date.DateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @mention 消息视图对象
 */
@Data
public class MentionVO {

    /**
     * 通知ID
     */
    private Long id;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 发送者名称
     */
    private String senderName;

    /**
     * 发送者头像
     */
    private String senderAvatar;

    /**
     * 接收者ID
     */
    private Long receiverId;

    /**
     * 接收者名称
     */
    private String receiverName;

    /**
     * 内容类型（comment 或 publish）
     */
    private String contentType;

    /**
     * 消息类型（mention、comment、private）
     */
    private String messageType;

    /**
     * 内容ID
     */
    private Long contentId;

    /**
     * 评论ID（可选）
     */
    private Long commentId;

    /**
     * 内容文本
     */
    private String content;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date createTime;

    /**
     * 是否已读
     */
    private Integer isRead;
}
