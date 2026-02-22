package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * 我的评论列表VO
 * 参考EyeDetailVo设计，用于展示用户自己发表的所有评论
 *
 * @author 致远
 */
@Data
public class MyCommentListVo {
    /**
     * 评论ID（主键）
     */
    private Long commentId;
    
    /**
     * 父评论ID（0表示一级评论）
     */
    private Long parentId;
    
    /**
     * 一级评论ID（如果是子评论）
     */
    private Long oneLevelId;
    
    /**
     * 关联的帖子ID
     */
    private Long contentId;
    
    /**
     * 评论内容
     */
    private String commentContent;
    
    /**
     * 评论发布时间
     */
    private Date createTime;
    
    /**
     * 回复的目标用户ID（如果是回复他人）
     */
    private Long toUserId;
    
    /**
     * 回复的目标用户昵称
     */
    private String toUserNickname;
    
    // ==================== 帖子相关信息 ====================
    /**
     * 帖子发布者昵称
     */
    private String postAuthorNickname;
    
    /**
     * 帖子内容摘要（前20个字符）
     */
    private String postContentSummary;
    
    /**
     * 帖子预览图片URL（第一张图片）
     */
    private String postImageUrl;
    
    // ==================== 父评论相关信息 ====================
    /**
     * 父评论内容（如果是子评论）
     */
    private String parentCommentContent;
    
    /**
     * 父评论作者昵称（如果是子评论）
     */
    private String parentCommentAuthorNickname;
    
    // ==================== 评论类型标识 ====================
    /**
     * 评论类型 1=帖子的一级评论 2=帖子的子评论 3=其他评论的回复
     */
    private Integer commentType;
    
    /**
     * 是否为一级评论
     */
    private Boolean isRootComment;
}