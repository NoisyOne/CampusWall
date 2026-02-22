package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.dto.CommentRemindDTO;
import com.oddfar.campus.business.domain.entity.CommentEntity;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.vo.CommentVo;
import com.oddfar.campus.business.domain.vo.MyCommentListVo;
import com.oddfar.campus.business.enums.CampusBizCodeEnum;
import com.oddfar.campus.business.mapper.CommentMapper;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.service.CommentRemindService;
import com.oddfar.campus.business.service.CommentService;
import com.oddfar.campus.business.service.EyeService;
import com.oddfar.campus.business.service.CampusFileService;
import com.oddfar.campus.business.domain.vo.CampusFileVo;
import com.oddfar.campus.common.annotation.Log;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.entity.SysUserEntity;
import com.oddfar.campus.common.exception.ServiceException;
import com.oddfar.campus.common.utils.SecurityUtils;
import com.oddfar.campus.common.utils.ServletUtils;
import com.oddfar.campus.common.utils.SpringUtils;
import com.oddfar.campus.common.utils.StringUtils;
import com.oddfar.campus.common.utils.ip.AddressUtils;
import com.oddfar.campus.common.utils.ip.IpUtils;
import com.oddfar.campus.framework.api.sysconfig.ConfigExpander;
import com.oddfar.campus.framework.mapper.SysUserMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, CommentEntity>
        implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ContentMapper contentMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private CampusFileService campusFileService;

    private static final Logger log = LoggerFactory.getLogger(CommentServiceImpl.class);

    @Override
    public PageResult<CommentEntity> page(CommentEntity comment) {
        return commentMapper.selectPage(comment);
    }

    @Override
    public PageResult<CommentVo> selectOneLevel(CommentEntity comment) {
        //设置分页
//        int firstIndex = (comment.getPageNum() - 1) * comment.getPageSize();
//        comment.setPageNum(firstIndex);

        ContentEntity content = contentMapper.selectById(comment.getContentId());

        if (content != null) {
            comment.setCommentId(content.getContentId());
            //开始分页，固定大小5
            PageUtils.startPage(5);
            //获取一级评论
            List<CommentVo> oneLevel = commentMapper.getOneLevel(comment);
            // 调试：查看子评论数量
            if (oneLevel != null && !oneLevel.isEmpty()) {
                System.out.println("=== 子评论数量统计 ===");
                for (CommentVo commentVo : oneLevel) {
                    System.out.println("评论ID: " + commentVo.getCommentId() + ", 子评论数: " + commentVo.getChildrenCount());
                }
            }

            //查询一级评论中的子评论有作者的
            if (oneLevel != null && oneLevel.size() > 0) {
                List<Long> commentIdList = oneLevel.stream().map(CommentVo::getCommentId).collect(Collectors.toList());
                List<CommentVo> oneLevelChild = commentMapper.getOneLevelChildHaveAuthor(commentIdList, content.getUserId());
                oneLevel.addAll(oneLevelChild);
            }

            setCommentOther(oneLevel);

            //封装分页数据
//            return new PageResult<CommentVo>(oneLevel, selectCommentCount(content.getContentId()));
            return PageUtils.getPageResult(oneLevel);
        } else {
            return null;
        }

    }

    @Override
    public PageResult<CommentVo> selectOneLevelChild(CommentEntity comment) {
        //开始分页，固定大小5
        PageUtils.startPage(5);
        List<CommentVo> oneLevelChild = commentMapper.getOneLevelChild(comment);
        setCommentOther(oneLevelChild);
        //封装分页数据
        return PageUtils.getPageResult(oneLevelChild);
    }

    @Override
    public List<CommentVo> selectOneLevelChildList(Long commentId) {
        CommentEntity commentEntity = commentMapper.selectById(commentId);
        if (commentEntity == null) {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(), CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
        }
        List<CommentVo> oneLevelChild = null;
        if (commentEntity.getOneLevelId() == -1) {
            oneLevelChild = commentMapper.getOneLevelChildList(commentEntity.getCommentId(), commentId);
        } else {
            oneLevelChild = commentMapper.getOneLevelChildList(commentId, commentEntity.getOneLevelId());
        }
        setCommentOther(oneLevelChild);

        return oneLevelChild;
    }

    @Override
    public CommentVo selectCommentVo(Long commentId) {
        return commentMapper.selectCommentVo(commentId);
    }

    @Override
    public List<CommentVo> selectOwnComment() {

        List<CommentVo> commentVos = commentMapper.selectOwnComment(SecurityUtils.getUserId());

        return commentVos;
    }

    @Override
    public Long selectCommentCount(Long contentId) {
        return commentMapper.getCommentCount(contentId);
    }

    @Override
    public Long insertComment(CommentEntity comment) {
        Long userId = SecurityUtils.getUserId();
        if (comment.getContentId() != null) {
        } else {
            CommentEntity commentEntity = commentMapper.selectById(comment.getCommentId());
            if (commentEntity == null) {
                throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(),
                        CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
            }
            comment.setParentId(commentEntity.getCommentId());
            if (commentEntity.getParentId() == 0) {
                comment.setOneLevelId(commentEntity.getCommentId());
                comment.setToUserId(null);
            } else {
                comment.setOneLevelId(commentEntity.getOneLevelId());
                comment.setToUserId(commentEntity.getUserId());
            }

            comment.setContentId(commentEntity.getContentId());
            System.out.println("设置后的 content_id: " + comment.getContentId());
        }

        // 先生成comment_id
        Long commentId = IdWorker.getId();
        comment.setCommentId(commentId);
        comment.setUserId(userId);
        comment.setIp(IpUtils.getIpAddr(ServletUtils.getRequest()));
        comment.setAddress(AddressUtils.getRealAddressByIP(comment.getIp()));

        // 插入评论表
        commentMapper.insert(comment);

        // 发送评论提醒
        sendCommentRemind(comment, userId);

        // 如果需要同时插入插眼表（可根据业务需求添加条件判断）
        // insertEyeForComment(userId, commentId);

        return commentId;
    }

    /**
     * 发送评论提醒
     * @param comment 评论实体
     * @param userId 当前用户ID
     */
    private void sendCommentRemind(CommentEntity comment, Long userId) {
        try {
            // 注入CommentRemindService
            CommentRemindService commentRemindService = SpringUtils.getBean(CommentRemindService.class);
            if (commentRemindService != null) {
                // 构造评论提醒DTO
                CommentRemindDTO remindDTO = new CommentRemindDTO();
                remindDTO.setSenderId(userId);
                remindDTO.setSenderName(getUserNickname(userId));
                remindDTO.setSenderAvatar(getUserAvatar(userId));
                remindDTO.setCommentId(comment.getCommentId());
                remindDTO.setParentCommentId(comment.getParentId() != null ? comment.getParentId() : comment.getCommentId());
                remindDTO.setContentId(comment.getContentId());
                remindDTO.setContent(buildRemindContent(comment));

                // 发送提醒
                commentRemindService.sendCommentRemind(remindDTO);
                log.info("评论提醒发送成功: commentId={}", comment.getCommentId());
            }
        } catch (Exception e) {
            // 记录日志但不影响主流程
            log.warn("发送评论提醒失败: commentId=" + comment.getCommentId() + ", error=" + e.getMessage());
        }
    }

    /**
     * 获取用户昵称
     */
    private String getUserNickname(Long userId) {
        try {
            SysUserEntity user = userMapper.selectUserById(userId);
            return user != null ? user.getNickName() : "未知用户";
        } catch (Exception e) {
            return "未知用户";
        }
    }

    /**
     * 获取用户头像
     */
    private String getUserAvatar(Long userId) {
        try {
            SysUserEntity user = userMapper.selectUserById(userId);
            return user != null ? user.getAvatar() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 构造提醒内容
     */
    private String buildRemindContent(CommentEntity comment) {
        String content = comment.getCoContent();
        if (content != null && content.length() > 20) {
            return content.substring(0, 20) + "...";
        }
        return content;
    }

    /**
     * 为评论同时创建插眼记录
     * @param userId 用户ID
     * @param commentId 评论ID
     */
    private void insertEyeForComment(Long userId, Long commentId) {
        try {
            // 注入EyeService
            EyeService eyeService = SpringUtils.getBean(EyeService.class);
            if (eyeService != null) {
                // 为目标评论创建插眼记录，targetType=2表示评论，targetId=commentId
                eyeService.insertEye(userId, 2, commentId, commentId, "评论时自动插眼");
            }
        } catch (Exception e) {
            // 记录日志但不影响主流程
            log.warn("为评论创建插眼记录失败: commentId=" + commentId + ", error=" + e.getMessage());
        }
    }

    @Override
    public int updateComment(CommentEntity comment) {
        return commentMapper.updateById(comment);
    }

   /* @Override
    public int delOwnComment(Long commentId) {
        CommentEntity commentEntity = commentMapper.selectById(commentId);
        if (commentEntity == null) {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(), CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
        }
        // 校验是否为当前用户的评论
        if (!commentEntity.getUserId().equals(SecurityUtils.getUserId())) {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_DEL_ERR.getMsg(), CampusBizCodeEnum.COMMENT_DEL_ERR.getCode());
        }

        // 获取当前评论所属的一级评论ID（oneLevelId）
        Long oneLevelId = commentEntity.getOneLevelId();
        // 特殊处理：如果是一级评论的直接子评论，oneLevelId就是一级评论ID
        // 如果是嵌套子评论，oneLevelId仍指向顶级一级评论ID

        // 执行删除操作
        int rows = commentMapper.deleteById(commentId);
        if (rows <= 0) {
            return 0; // 删除失败，返回0
        }

        // 查询该一级评论下的最新子评论总数（包含所有层级的子评论）
        return commentMapper.countChildrenByOneLevelId(oneLevelId);
    }*/
   @Transactional
   public int delOwnComment(Long commentId) {
       CommentEntity commentEntity = commentMapper.selectById(commentId);
       // 验证评论存在且为当前用户所有
       if (commentEntity == null || !commentEntity.getUserId().equals(SecurityUtils.getUserId())) {
           throw new ServiceException(CampusBizCodeEnum.COMMENT_DEL_ERR.getMsg(),
                   CampusBizCodeEnum.COMMENT_DEL_ERR.getCode());
       }

       // 收集所有需要删除的评论ID
       List<Long> deleteIds = new ArrayList<>();
       deleteIds.add(commentId);

       // 判断是否为根评论
       if (commentEntity.getOneLevelId() == null || commentEntity.getOneLevelId() == 0) {
           // 根评论：批量处理所有one_level_id为当前评论ID的子评论
           commentMapper.updateDelFlagByOneLevelId(commentId);
       } else {
           // 非根评论：递归处理所有子评论
           collectChildComments(commentId, deleteIds);
           if (deleteIds.size() > 1) {
               commentMapper.batchUpdateDelFlag(deleteIds.subList(1, deleteIds.size()));
           }
       }

       // 最后更新自身状态
       return commentMapper.updateDelFlagById(commentId);
   }

    // 递归收集所有子评论ID
    private void collectChildComments(Long parentId, List<Long> deleteIds) {
        List<Long> childIds = commentMapper.selectChildCommentIds(parentId);
        if (childIds != null && !childIds.isEmpty()) {
            deleteIds.addAll(childIds);
            // 递归处理子评论的子评论
            for (Long childId : childIds) {
                collectChildComments(childId, deleteIds);
            }
        }
    }

    private void setCommentOther(List<CommentVo> commentVos) {
        String userDefaultAvatar = ConfigExpander.getUserDefaultAvatar();
        commentVos.stream().forEach(commentVo -> {
            if (StringUtils.isEmpty(commentVo.getAvatar())) {
                commentVo.setAvatar(userDefaultAvatar);
            }
        });

    }

    @Override
    public PageResult<MyCommentListVo> getMyCommentList(Long userId, Integer pageNum, Integer pageSize) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }

        // 查询用户的所有评论记录
        LambdaQueryWrapper<CommentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CommentEntity::getUserId, userId)
                .eq(CommentEntity::getDelFlag, 0)
                .orderByDesc(CommentEntity::getCreateTime)
                .orderByAsc(CommentEntity::getCommentId); // 按主键升序排列，保证数据一致性

        Page<CommentEntity> page = new Page<>(pageNum, pageSize);
        Page<CommentEntity> resultPage = commentMapper.selectPage(page, queryWrapper);

        // 转换为详情VO
        List<MyCommentListVo> detailList = new ArrayList<>();
        log.info("开始转换我的评论详情，总记录数: {}", resultPage.getRecords().size());

        for (int i = 0; i < resultPage.getRecords().size(); i++) {
            CommentEntity comment = resultPage.getRecords().get(i);
            log.info("处理第{}条评论: commentId={}, contentId={}, parentId={}",
                     i+1, comment.getCommentId(), comment.getContentId(), comment.getParentId());

            MyCommentListVo detailVo = convertToMyCommentListVo(comment);
            if (detailVo != null) {
                detailList.add(detailVo);
                log.info("成功转换第{}条评论", i+1);
            } else {
                log.warn("第{}条评论转换失败或数据无效", i+1);
            }
        }

        log.info("转换完成，有效记录数: {}", detailList.size());

        return new PageResult<MyCommentListVo>(detailList, resultPage.getTotal());
    }

    /**
     * 将CommentEntity转换为MyCommentListVo
     */
    private MyCommentListVo convertToMyCommentListVo(CommentEntity comment) {
        MyCommentListVo detailVo = new MyCommentListVo();
        detailVo.setCommentId(comment.getCommentId());
        detailVo.setParentId(comment.getParentId());
        detailVo.setOneLevelId(comment.getOneLevelId());
        detailVo.setContentId(comment.getContentId());
        detailVo.setCommentContent(comment.getCoContent());
        detailVo.setCreateTime(comment.getCreateTime());
        detailVo.setToUserId(comment.getToUserId());

        // 判断评论类型
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            // 一级评论
            detailVo.setCommentType(1);
            detailVo.setIsRootComment(true);
        } else if (comment.getOneLevelId() != null && comment.getOneLevelId().equals(comment.getParentId())) {
            // 帖子的直接子评论
            detailVo.setCommentType(2);
            detailVo.setIsRootComment(false);
        } else {
            // 其他评论的回复
            detailVo.setCommentType(3);
            detailVo.setIsRootComment(false);
        }

        try {
            // 获取回复的目标用户信息
            if (comment.getToUserId() != null && comment.getToUserId() > 0) {
                SysUserEntity targetUser = userMapper.selectUserById(comment.getToUserId());
                if (targetUser != null) {
                    detailVo.setToUserNickname(targetUser.getNickName());
                }
            }

            // 如果是子评论，获取父评论信息
            if (comment.getParentId() != null && comment.getParentId() > 0) {
                CommentEntity parentComment = commentMapper.selectById(comment.getParentId());
                if (parentComment != null) {
                    detailVo.setParentCommentContent(parentComment.getCoContent());

                    // 获取父评论作者信息
                    SysUserEntity parentAuthor = userMapper.selectUserById(parentComment.getUserId());
                    if (parentAuthor != null) {
                        detailVo.setParentCommentAuthorNickname(parentAuthor.getNickName());
                    }
                }
            }

            // 获取原帖信息
            ContentEntity content = contentMapper.selectById(comment.getContentId());
            log.info("查询原帖结果: contentId={}, content={}", comment.getContentId(), content);
            if (content != null && content.getDelFlag() == 0 && content.getStatus() == 1) {
                log.info("处理原帖信息: contentId={}, content={}, userId={}, type={}, fileCount={}, delFlag={}, status={}",
                         content.getContentId(), content.getContent(), content.getUserId(),
                         content.getType(), content.getFileCount(), content.getDelFlag(), content.getStatus());

                // 获取原帖发布者信息
                SysUserEntity postAuthor = userMapper.selectUserById(content.getUserId());
                log.info("查询原帖作者结果: userId={}, user={}", content.getUserId(), postAuthor);
                if (postAuthor != null) {
                    detailVo.setPostAuthorNickname(postAuthor.getNickName());
                    log.info("设置原帖作者昵称: {}", postAuthor.getNickName());
                } else {
                    log.warn("未找到原帖作者信息: userId={}", content.getUserId());
                }

                // 设置原帖内容摘要
                String contentText = content.getContent();
                if (contentText != null && contentText.length() > 20) {
                    detailVo.setPostContentSummary(contentText.substring(0, 20) + "...");
                } else {
                    detailVo.setPostContentSummary(contentText);
                }
                log.debug("设置原帖内容摘要: {}", detailVo.getPostContentSummary());

                // 获取原帖图片（如果有）
                if (content.getType() == 1 && content.getFileCount() > 0) {
                    CampusFileVo fileVo = campusFileService.getContentFile(content.getContentId());
                    log.info("查询帖子文件结果: contentId={}, fileVo={}", content.getContentId(), fileVo);
                    if (fileVo != null && fileVo.getFileUrls() != null && !fileVo.getFileUrls().isEmpty()) {
                        // 只返回第一张图片作为预览
                        detailVo.setPostImageUrl(fileVo.getFileUrls().get(0));
                        log.info("设置原帖图片URL: {}", fileVo.getFileUrls().get(0));
                    } else {
                        log.warn("帖子文件为空或无URL: fileVo={}, fileUrls={}", fileVo,
                                fileVo != null ? fileVo.getFileUrls() : null);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("转换我的评论详情时出错: commentId={}, error={}", comment.getCommentId(), e.getMessage());
            return null;
        }

        log.info("返回MyCommentListVo: commentType={}, commentContent={}, parentCommentContent={}, postImageUrl={}",
                 detailVo.getCommentType(), detailVo.getCommentContent(),
                 detailVo.getParentCommentContent(), detailVo.getPostImageUrl());

        return detailVo;
    }
}




