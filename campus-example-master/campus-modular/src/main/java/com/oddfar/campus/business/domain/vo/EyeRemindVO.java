package com.oddfar.campus.business.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 插眼提醒VO
 * 用于返回插眼提醒相关信息
 */
@Data
public class EyeRemindVO {
    
    private Long remindId;
    
    private Long senderId;
    
    private String senderName;
    
    private String senderAvatar;
    
    private Integer targetType; // 1-帖子 2-评论
    
    private Long targetId;
    
    private String content;
    
    private String linkUrl;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date createTime;
    
    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;
    
    // 目标内容相关信息
    private String targetTitle; // 帖子标题或评论摘要
    private String targetContent; // 目标内容
}