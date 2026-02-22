package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("campus_mention")
public class MentionEntity {

    @TableId("mention_id")
    private Long mentionId;

    @TableField("sender_id")
    private Long senderId;

    @TableField("sender_name")
    private String senderName;

    @TableField("sender_avatar")
    private String senderAvatar;

    @TableField("receiver_id")
    private Long receiverId;

    @TableField("receiver_name")
    private String receiverName;

    @TableField("content_type")
    private String contentType;

    @TableField("message_type")
    private String messageType;

    @TableField("content_id")
    private Long contentId;

    @TableField("comment_id")
    private Long commentId;

    @TableField("content")
    private String content;

    @TableField("is_read")
    private Integer isRead; // 0未读，1已读

    @TableField("created_at")
    private Date createdAt;
}
