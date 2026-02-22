package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 插眼提醒实体类
 * 对应数据库表 campus_eye_remind
 */
@Data
@TableName("campus_eye_remind")
public class EyeRemindEntity {
    
    @TableId(type = IdType.AUTO)
    private Long remindId;
    
    private Long senderId; // 发送者ID
    
    private String senderName; // 发送者姓名
    
    private String senderAvatar; // 发送者头像
    
    private Long receiverId; // 接收者ID
    
    private Integer targetType; // 目标类型：1-帖子 2-评论
    
    private Long targetId; // 目标ID
    
    private String content; // 提醒内容
    
    private String linkUrl; // 链接地址
    
    private Integer isRead; // 是否已读：0-未读，1-已读
    
    private Integer status; // 状态：0-正常 1-已删除
    
    private Date createTime; // 创建时间
    
    private Date updateTime; // 更新时间
}