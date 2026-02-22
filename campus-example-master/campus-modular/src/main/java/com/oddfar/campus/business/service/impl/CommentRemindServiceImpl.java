package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.dto.CommentRemindDTO;
import com.oddfar.campus.business.domain.entity.CommentRemindEntity;
import com.oddfar.campus.business.domain.vo.CommentRemindVO;
import com.oddfar.campus.business.mapper.CommentRemindMapper;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.mapper.CommentMapper;
import com.oddfar.campus.business.service.CommentRemindService;
import com.alibaba.fastjson2.JSON;
import com.oddfar.campus.framework.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 评论提醒Service实现类
 */
@Slf4j
@Service
public class CommentRemindServiceImpl extends ServiceImpl<CommentRemindMapper, CommentRemindEntity> implements CommentRemindService {

    @Autowired
    private CommentRemindMapper commentRemindMapper;

    @Autowired
    private ContentMapper contentMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentRemindVO sendCommentRemind(CommentRemindDTO req) {
        log.info("开始发送评论提醒: senderId={}, commentId={}, parentCommentId={}",
                 req.getSenderId(), req.getCommentId(), req.getParentCommentId());

        // 查询需要提醒的用户
        List<Long> remindUserIds = commentRemindMapper.selectRemindUserIds(
            req.getCommentId(), req.getParentCommentId(), req.getContentId());
        
        if (remindUserIds == null || remindUserIds.isEmpty()) {
            log.warn("未找到需要提醒的用户");
            throw new RuntimeException("没有找到需要提醒的用户");
        }

        log.info("找到 {} 个需要提醒的用户: {}", remindUserIds.size(), remindUserIds);

        // 为第一个用户创建主提醒记录（用于返回）
        CommentRemindEntity mainRemindEntity = createRemindEntity(req, remindUserIds.get(0));
        commentRemindMapper.insert(mainRemindEntity);
        log.info("主评论提醒记录已保存，remindId={}", mainRemindEntity.getRemindId());

        // 为其他用户创建提醒记录
        for (int i = 1; i < remindUserIds.size(); i++) {
            CommentRemindEntity remindEntity = createRemindEntity(req, remindUserIds.get(i));
            commentRemindMapper.insert(remindEntity);
            log.info("为用户 {} 创建评论提醒记录，remindId={}", remindUserIds.get(i), remindEntity.getRemindId());
        }

        // 转换为主VO对象
        CommentRemindVO mainRemindVO = new CommentRemindVO();
        BeanUtils.copyProperties(mainRemindEntity, mainRemindVO);
        mainRemindVO.setRemindId(mainRemindEntity.getRemindId());
        mainRemindVO.setCreateTime(mainRemindEntity.getCreateTime());
        mainRemindVO.setIsRead(mainRemindEntity.getIsRead());

        // 向所有需要提醒的用户发送WebSocket通知
        broadcastRemindNotification(mainRemindVO, remindUserIds, req.getSenderId());

        return mainRemindVO;
    }

    /**
     * 创建提醒实体
     */
    private CommentRemindEntity createRemindEntity(CommentRemindDTO req, Long receiverId) {
        CommentRemindEntity remindEntity = new CommentRemindEntity();
        remindEntity.setRemindId(System.currentTimeMillis());
        remindEntity.setSenderId(req.getSenderId());
        remindEntity.setSenderName(req.getSenderName());
        remindEntity.setSenderAvatar(req.getSenderAvatar());
        remindEntity.setReceiverId(receiverId);
        remindEntity.setCommentId(req.getCommentId());
        remindEntity.setParentCommentId(req.getParentCommentId());
        remindEntity.setContentId(req.getContentId());
        remindEntity.setContent(req.getContent());
        remindEntity.setIsRead(0); // 默认未读
        remindEntity.setStatus(0); // 正常状态
        remindEntity.setCreateTime(new Date());
        remindEntity.setUpdateTime(new Date());
        return remindEntity;
    }

    @Override
    public Long getUnreadCommentRemindCount(Long userId) {
        try {
            return commentRemindMapper.selectUnreadCount(userId);
        } catch (Exception e) {
            log.error("获取未读评论提醒数量失败", e);
            return 0L;
        }
    }

    @Override
    public List<CommentRemindVO> getCommentRemindList(Long userId) {
        try {
            return commentRemindMapper.selectCommentRemindList(userId);
        } catch (Exception e) {
            log.error("获取评论提醒列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public boolean markAsRead(Long remindId) {
        try {
            CommentRemindEntity updateEntity = new CommentRemindEntity();
            updateEntity.setRemindId(remindId);
            updateEntity.setIsRead(1); // 标记为已读
            updateEntity.setUpdateTime(new Date());

            return this.updateById(updateEntity);
        } catch (Exception e) {
            log.error("标记评论提醒为已读失败", e);
            return false;
        }
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        try {
            LambdaQueryWrapper<CommentRemindEntity> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.eq(CommentRemindEntity::getReceiverId, userId)
                         .eq(CommentRemindEntity::getIsRead, 0)  // 只更新未读消息
                         .eq(CommentRemindEntity::getStatus, 0); // 只更新正常状态

            CommentRemindEntity updateEntity = new CommentRemindEntity();
            updateEntity.setIsRead(1); // 标记为已读
            updateEntity.setUpdateTime(new Date());

            return this.update(updateEntity, updateWrapper);
        } catch (Exception e) {
            log.error("标记所有评论提醒为已读失败", e);
            return false;
        }
    }

    @Override
    public boolean clearAllCommentReminds(Long userId) {
        try {
            LambdaQueryWrapper<CommentRemindEntity> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(CommentRemindEntity::getReceiverId, userId)
                         .eq(CommentRemindEntity::getStatus, 0); // 只删除正常状态的消息

            return this.remove(deleteWrapper);
        } catch (Exception e) {
            log.error("清除所有评论提醒失败", e);
            return false;
        }
    }

    /**
     * 广播提醒通知
     */
    private void broadcastRemindNotification(CommentRemindVO remindVO, List<Long> remindUserIds, Long senderId) {
        log.info("开始广播评论提醒通知，总共 {} 个用户需要通知", remindUserIds.size());

        // 构造WebSocket消息
        Map<String, Object> messageObject = new HashMap<>();
        messageObject.put("type", "comment_remind");
        messageObject.put("data", remindVO);

        // 获取当前在线用户列表用于调试
        ConcurrentHashMap<String, WebSocketServer> onlineClients = WebSocketServer.getClients();
        log.info("当前在线用户数: {}, 在线用户列表: {}",
                 WebSocketServer.getOnlineCount().get(), onlineClients.keySet());

        int successCount = 0;
        int failCount = 0;
        int skipCount = 0;

        // 向每个需要提醒的用户发送消息
        for (Long userId : remindUserIds) {
            if (!userId.equals(senderId)) { // 不给自己发送
                String userIdStr = String.valueOf(userId);
                boolean isUserOnline = onlineClients.containsKey(userIdStr);

                log.info("准备向用户 {} 发送提醒，用户在线状态: {}", userId, isUserOnline ? "在线" : "离线");

                try {
                    WebSocketServer.sendInfo(JSON.toJSONString(messageObject), userIdStr);
                    log.info("✅ 成功向用户 {} 发送评论提醒", userId);
                    successCount++;
                } catch (IOException e) {
                    log.error("❌ 向用户 {} 发送评论提醒失败: {}", userId, e.getMessage());
                    failCount++;
                }
            } else {
                log.info("跳过给自己发送提醒: userId={}", userId);
                skipCount++;
            }
        }

        log.info("评论提醒广播完成 - 成功: {}, 失败: {}, 跳过: {}, 总计: {}",
                 successCount, failCount, skipCount, remindUserIds.size());
    }
}