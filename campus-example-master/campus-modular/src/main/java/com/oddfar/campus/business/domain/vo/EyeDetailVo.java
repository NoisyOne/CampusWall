package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 插眼详情VO
 *
 * @author 致远
 */
@Data
public class EyeDetailVo {
    /**
     * 评论ID（主键）
     */
    private Long commentId;
    
    /**
     * 目标类型 1=帖子 2=评论
     */
    private Integer targetType;
    
    /**
     * 目标ID
     */
    private Long targetId;
    
    /**
     * 插眼时间
     */
    private Date createTime;
    
    /**
     * 备注内容
     */
    private String remark;
    
    // ==================== 帖子相关信息 ====================
    /**
     * 帖子发布者昵称
     */
    private String postAuthorNickname;
    
    /**
     * 帖子内容
     */
    private String postContent;
    
    /**
     * 帖子预览图片URL（第一张图片）
     */
    private String postImageUrl;
    
    // ==================== 评论相关信息 ====================
    /**
     * 评论发布者昵称
     */
    private String commentAuthorNickname;
    
    /**
     * 评论内容
     */
    private String commentContent;
}