package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oddfar.campus.business.domain.entity.CommentEntity;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.entity.EyeEntity;
import com.oddfar.campus.business.domain.vo.EyeDetailVo;
import com.oddfar.campus.business.mapper.CommentMapper;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.mapper.EyeMapper;
import com.oddfar.campus.business.service.EyeService;
import com.oddfar.campus.business.service.CampusFileService;
import com.oddfar.campus.business.domain.vo.CampusFileVo;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.exception.ServiceException;
import com.oddfar.campus.common.utils.StringUtils;
import com.oddfar.campus.framework.mapper.SysUserMapper;
import com.oddfar.campus.common.domain.entity.SysUserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 插眼服务实现类
 *
 * @author 致远
 */
@Service
public class EyeServiceImpl implements EyeService {

    private static final Logger log = LoggerFactory.getLogger(EyeServiceImpl.class);

    @Autowired
    private EyeMapper eyeMapper;
    
    @Autowired
    private ContentMapper contentMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private CampusFileService campusFileService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertEye(Long userId, Integer targetType, Long targetId, Long commentId, String remark) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (targetType == null || (targetType != 1 && targetType != 2)) {
            throw new ServiceException("目标类型无效，1=帖子，2=评论");
        }
        if (targetId == null || targetId <= 0) {
            throw new ServiceException("目标ID无效");
        }
        if (commentId == null || commentId <= 0) {
            throw new ServiceException("评论ID无效");
        }

        // 先查询是否已存在未取消的插眼记录
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(EyeEntity::getTargetType, targetType)
                .eq(EyeEntity::getTargetId, targetId)
                .eq(EyeEntity::getIsCancel, 0); // 只查询未取消的记录

        EyeEntity existingEye = eyeMapper.selectOne(queryWrapper);
        
        if (existingEye != null) {
            // 如果已存在，更新备注和commentId
            existingEye.setRemark(remark);
            existingEye.setCommentId(commentId);
            int updateResult = eyeMapper.updateById(existingEye);
            if (updateResult > 0) {
                log.info("用户 {} 更新对目标类型 {} 目标ID {} 的插眼备注：{}", userId, targetType, targetId, remark);
                return true;
            } else {
                log.error("用户 {} 更新对目标类型 {} 目标ID {} 的插眼备注失败", userId, targetType, targetId);
                throw new ServiceException("更新插眼备注失败");
            }
        }

        // 创建新的插眼记录
        EyeEntity eyeEntity = new EyeEntity();
        eyeEntity.setUserId(userId);
        eyeEntity.setTargetType(targetType);
        eyeEntity.setTargetId(targetId);
        eyeEntity.setCommentId(commentId);
        eyeEntity.setIsNotify(1); // 默认开启提醒
        eyeEntity.setIsCancel(0); // 未取消
        eyeEntity.setCreateTime(new Date());
        eyeEntity.setRemark(remark); // 设置备注内容

        int result = eyeMapper.insert(eyeEntity);
        
        if (result > 0) {
            log.info("用户 {} 对目标类型 {} 目标ID {} 插眼成功，备注：{}", userId, targetType, targetId, remark);
            return true;
        } else {
            log.error("用户 {} 对目标类型 {} 目标ID {} 插眼失败", userId, targetType, targetId);
            throw new ServiceException("插眼失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelEye(Long userId, Long commentId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (commentId == null || commentId <= 0) {
            throw new ServiceException("评论ID无效");
        }

        // 直接通过commentId查找对应的插眼记录
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(EyeEntity::getCommentId, commentId)
                .eq(EyeEntity::getIsCancel, 0); // 只查找未取消的记录

        EyeEntity eyeEntity = eyeMapper.selectOne(queryWrapper);
        
        if (eyeEntity == null) {
            log.info("用户 {} 未找到commentId为 {} 的插眼记录", userId, commentId);
            return false;
        }

        // 更新为已取消状态
        eyeEntity.setIsCancel(1);
        
        int result = eyeMapper.updateById(eyeEntity);
        
        if (result > 0) {
            log.info("用户 {} 成功取消commentId为 {} 的插眼记录", userId, commentId);
            return true;
        } else {
            log.error("用户 {} 取消commentId为 {} 的插眼记录失败", userId, commentId);
            throw new ServiceException("取消插眼失败");
        }
    }

    @Override
    public boolean isEyed(Long userId, Integer targetType, Long targetId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (targetType == null || (targetType != 1 && targetType != 2)) {
            throw new ServiceException("目标类型无效，1=帖子，2=评论");
        }
        if (targetId == null || targetId <= 0) {
            throw new ServiceException("目标ID无效");
        }

        // 查询是否存在未取消的插眼记录
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(EyeEntity::getTargetType, targetType)
                .eq(EyeEntity::getTargetId, targetId)
                .eq(EyeEntity::getIsCancel, 0); // 只查询未取消的记录

        EyeEntity eyeEntity = eyeMapper.selectOne(queryWrapper);
        
        return eyeEntity != null;
    }

    @Override
    public java.util.List<EyeEntity> getEyeList(Long userId, Integer targetType) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (targetType != null && targetType != 1 && targetType != 2) { // targetType可以为null，表示查询所有类型
            throw new ServiceException("目标类型无效，1=帖子，2=评论");
        }

        // 查询用户的所有未取消的插眼记录
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(targetType != null, EyeEntity::getTargetType, targetType) // 如果targetType不为null，则按类型过滤
                .eq(EyeEntity::getIsCancel, 0) // 只查询未取消的记录
                .orderByDesc(EyeEntity::getCreateTime); // 按创建时间倒序排列

        return eyeMapper.selectList(queryWrapper);
    }

    @Override
    public PageResult<EyeEntity> getEyeList(Long userId, Integer targetType, Integer pageNum, Integer pageSize) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1; // 默认第一页
        }
        if (pageSize == null || pageSize < 1 || pageSize > 100) {
            pageSize = 10; // 默认每页10条，最大不超过100
        }
        // targetType可以为null，表示查询所有类型，这里不再校验

        // 构建查询条件
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(targetType != null, EyeEntity::getTargetType, targetType) // 如果targetType不为null，则按类型过滤
                .eq(EyeEntity::getIsCancel, 0) // 只查询未取消的记录
                .orderByDesc(EyeEntity::getCreateTime); // 按创建时间倒序排列

        // 执行分页查询
        Page<EyeEntity> page = new Page<>(pageNum, pageSize);
        Page<EyeEntity> resultPage = eyeMapper.selectPage(page, queryWrapper);

        // 封装分页结果
        return new PageResult<EyeEntity>(resultPage.getRecords(), resultPage.getTotal());
    }

    @Override
    public PageResult<EyeDetailVo> getEyeDetailList(Long userId, Integer pageNum, Integer pageSize) {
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

        // 查询用户的插眼记录
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(EyeEntity::getIsCancel, 0)
                .orderByDesc(EyeEntity::getCreateTime)
                .orderByAsc(EyeEntity::getCommentId); // 按主键升序排列，保证数据一致性

        Page<EyeEntity> page = new Page<>(pageNum, pageSize);
        Page<EyeEntity> resultPage = eyeMapper.selectPage(page, queryWrapper);

        // 转换为详情VO
        List<EyeDetailVo> detailList = new ArrayList<>();
        log.info("开始转换插眼详情，总记录数: {}", resultPage.getRecords().size());
        
        for (int i = 0; i < resultPage.getRecords().size(); i++) {
            EyeEntity eye = resultPage.getRecords().get(i);
            log.info("处理第{}条记录: commentId={}, targetType={}, targetId={}", 
                     i+1, eye.getCommentId(), eye.getTargetType(), eye.getTargetId());
            
            EyeDetailVo detailVo = convertToDetailVo(eye);
            if (detailVo != null) {
                detailList.add(detailVo);
                log.info("成功转换第{}条记录", i+1);
            } else {
                log.warn("第{}条记录转换失败或数据无效", i+1);
            }
        }
        
        log.info("转换完成，有效记录数: {}", detailList.size());

        return new PageResult<EyeDetailVo>(detailList, resultPage.getTotal());
    }

    /**
     * 将EyeEntity转换为EyeDetailVo
     */
    private EyeDetailVo convertToDetailVo(EyeEntity eye) {
        EyeDetailVo detailVo = new EyeDetailVo();
        detailVo.setCommentId(eye.getCommentId());
        detailVo.setTargetType(eye.getTargetType());
        detailVo.setTargetId(eye.getTargetId());
        detailVo.setCreateTime(eye.getCreateTime());
        detailVo.setRemark(eye.getRemark());

        try {
            if (eye.getTargetType() == 1) {
                // 帖子类型
                ContentEntity content = contentMapper.selectById(eye.getTargetId());
                log.info("=== 帖子插眼调试信息 ===");
                log.info("查询帖子结果: targetId={}, content={}", eye.getTargetId(), content);
                if (content != null) {
                    log.info("帖子详细信息: contentId={}, userId={}, content={}, delFlag={}, status={}", 
                             content.getContentId(), content.getUserId(), content.getContent(), 
                             content.getDelFlag(), content.getStatus());
                }
                if (content != null && content.getDelFlag() == 0 && content.getStatus() == 1) {
                    log.info("处理帖子插眼: contentId={}, content={}, fileCount={}", 
                             content.getContentId(), content.getContent(), content.getFileCount());
                    
                    // 获取帖子发布者信息
                    SysUserEntity postAuthor = userMapper.selectUserById(content.getUserId());
                    if (postAuthor != null) {
                        detailVo.setPostAuthorNickname(postAuthor.getNickName());
                        log.info("帖子作者昵称: {}", postAuthor.getNickName());
                    }
                    
                    // 设置帖子内容
                    detailVo.setPostContent(content.getContent());
                    log.info("已设置帖子内容到VO: postContent={}", detailVo.getPostContent());
                    
                    // 获取帖子图片（如果有）
                    if (content.getType() == 1 && content.getFileCount() > 0) {
                        CampusFileVo fileVo = campusFileService.getContentFile(content.getContentId());
                        if (fileVo != null && fileVo.getFileUrls() != null && !fileVo.getFileUrls().isEmpty()) {
                            // 只返回第一张图片作为预览
                            detailVo.setPostImageUrl(fileVo.getFileUrls().get(0));
                            log.info("设置帖子图片URL: {}", fileVo.getFileUrls().get(0));
                        }
                    }
                } else {
                    return null; // 帖子已被删除或下架
                }
            } else if (eye.getTargetType() == 2) {
                // 评论类型
                log.info("开始查询评论: targetId={}, targetType={}", eye.getTargetId(), eye.getTargetType());
                CommentEntity comment = commentMapper.selectById(eye.getTargetId());
                log.info("=== 评论插眼调试信息 ===");
                log.info("查询评论结果: targetId={}, comment={}", eye.getTargetId(), comment);
                if (comment != null) {
                    log.info("评论详细信息: commentId={}, userId={}, coContent='{}', delFlag={}, contentId={}", 
                             comment.getCommentId(), comment.getUserId(), comment.getCoContent(), 
                             comment.getDelFlag(), comment.getContentId());
                    // 特别检查coContent字段
                    log.info("coContent字段值: '{}'", comment.getCoContent());
                    log.info("coContent是否为null: {}", comment.getCoContent() == null);
                    log.info("coContent是否为空字符串: {}", comment.getCoContent() != null && comment.getCoContent().isEmpty());
                } else {
                    log.error("未找到评论记录: targetId={}", eye.getTargetId());
                }
                if (comment != null && comment.getDelFlag() == 0) {
                    log.info("处理评论插眼: commentId={}, userId={}, coContent={}, delFlag={}", 
                             comment.getCommentId(), comment.getUserId(), comment.getCoContent(), comment.getDelFlag());
                    
                    // 获取评论发布者信息
                    SysUserEntity commentAuthor = userMapper.selectUserById(comment.getUserId());
                    log.info("查询评论作者结果: userId={}, user={}", comment.getUserId(), commentAuthor);
                    if (commentAuthor != null) {
                        detailVo.setCommentAuthorNickname(commentAuthor.getNickName());
                        log.info("设置评论作者昵称: {}", commentAuthor.getNickName());
                    } else {
                        log.warn("未找到评论作者信息: userId={}", comment.getUserId());
                    }
                    
                    // 设置评论内容
                    String coContent = comment.getCoContent();
                    log.info("准备设置评论内容: 原始coContent='{}'", coContent);
                    detailVo.setCommentContent(coContent);
                    // 注意：不设置commentId，保持使用插眼记录本身的commentId
                    log.info("已设置评论内容到VO: commentContent='{}'", detailVo.getCommentContent());
                    log.info("VO中commentContent是否为null: {}", detailVo.getCommentContent() == null);
                    log.info("VO中commentContent是否为空字符串: {}", detailVo.getCommentContent() != null && detailVo.getCommentContent().isEmpty());
                    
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
                        
                        // 设置原帖内容
                        detailVo.setPostContent(content.getContent());
                        log.debug("设置原帖内容: {}", content.getContent());
                        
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
                } else {
                    return null; // 评论已被删除
                }
            }
        } catch (Exception e) {
            log.warn("转换插眼详情时出错: commentId={}, error={}", eye.getCommentId(), e.getMessage());
            return null;
        }

        log.info("返回EyeDetailVo: targetType={}, commentContent={}, postImageUrl={}", 
                 detailVo.getTargetType(), detailVo.getCommentContent(), detailVo.getPostImageUrl());
        
        return detailVo;
    }

    @Override
    public String getEyeRemark(Long userId, Integer targetType, Long targetId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new ServiceException("用户ID无效");
        }
        if (targetType == null || (targetType != 1 && targetType != 2)) {
            throw new ServiceException("目标类型无效，1=帖子，2=评论");
        }
        if (targetId == null || targetId <= 0) {
            throw new ServiceException("目标ID无效");
        }

        // 查询对应的插眼记录
        LambdaQueryWrapper<EyeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeEntity::getUserId, userId)
                .eq(EyeEntity::getTargetType, targetType)
                .eq(EyeEntity::getTargetId, targetId)
                .eq(EyeEntity::getIsCancel, 0); // 只查询未取消的记录

        EyeEntity eyeEntity = eyeMapper.selectOne(queryWrapper);
        
        return eyeEntity != null ? eyeEntity.getRemark() : null;
    }

    /**
     * 验证备注是否包含emoji字符
     * @param remark 备注内容
     * @return true表示有效（不含emoji），false表示包含emoji
     */
    private boolean isValidRemark(String remark) {
        if (remark == null || remark.isEmpty()) {
            return true;
        }
        
        // 使用正则表达式检测常见的emoji范围
        // 这个正则涵盖了大部分emoji字符范围
        String emojiPattern = "[\uD83C-\uDBFF\uDC00-\uDFFF]+";
        return !remark.matches(".*" + emojiPattern + ".*");
    }
}