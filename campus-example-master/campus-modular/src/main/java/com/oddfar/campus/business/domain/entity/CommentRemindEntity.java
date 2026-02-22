package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 评论提醒实体类
 * 对应数据库表 campus_comment_remind
 */
@Data
@TableName("campus_comment_remind")
public class CommentRemindEntity {
    
    @TableId(type = IdType.AUTO)
    private Long remindId;
    
    private Long senderId; // 发送者ID
    
    private String senderName; // 发送者姓名
    
    private String senderAvatar; // 发送者头像
    
    private Long receiverId; // 接收者ID
    
    private Long commentId; // 评论ID
    
    private Long parentCommentId; // 父评论ID（如果是回复评论）
    
    private Long contentId; // 原帖ID
    
    private String content; // 提醒内容
    
    private Integer isRead; // 是否已读：0-未读，1-已读
    
    private Integer status; // 状态：0-正常 1-已删除
    
    private Date createTime; // 创建时间
    
    private Date updateTime; // 更新时间
}