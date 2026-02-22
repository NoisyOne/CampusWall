package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.dto.EyeRemindDTO;
import com.oddfar.campus.business.domain.entity.CommentEntity;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.entity.EyeRemindEntity;
import com.oddfar.campus.business.domain.vo.EyeRemindVO;
import com.oddfar.campus.business.mapper.CommentMapper;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.mapper.EyeRemindMapper;
import com.oddfar.campus.business.service.EyeRemindService;
import com.oddfar.campus.common.utils.SecurityUtils;
import com.oddfar.campus.framework.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插眼提醒服务实现类
 */
@Slf4j
@Service
public class EyeRemindServiceImpl extends ServiceImpl<EyeRemindMapper, EyeRemindEntity> implements EyeRemindService {

    @Autowired
    private EyeRemindMapper eyeRemindMapper;

    @Autowired
    private ContentMapper contentMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EyeRemindVO sendEyeRemind(EyeRemindDTO req) {
        log.info("开始发送插眼提醒: senderId={}, targetType={}, targetId={}",
                 req.getSenderId(), req.getTargetType(), req.getTargetId());

        // 验证发送权限
        if (!validateSendPermission(req.getSenderId(), req.getTargetType(), req.getTargetId())) {
            throw new RuntimeException("无权限发送插眼提醒");
        }

        // 查询所有插眼用户
        log.info("开始查询插眼用户: targetType={}, targetId={}", req.getTargetType(), req.getTargetId());
        List<Long> eyeUserIds = eyeRemindMapper.selectEyeUserIdsByTarget(req.getTargetType(), req.getTargetId());
        if (eyeUserIds == null || eyeUserIds.isEmpty()) {
            log.warn("未找到插眼用户: targetType={}, targetId={}", req.getTargetType(), req.getTargetId());
            throw new RuntimeException("没有找到插眼用户");
        }

        log.info("找到 {} 个插眼用户: {}", eyeUserIds.size(), eyeUserIds);

        // 为第一个用户创建主提醒记录（用于返回）
        EyeRemindEntity mainRemindEntity = createRemindEntity(req, eyeUserIds.get(0));
        eyeRemindMapper.insertEyeRemind(mainRemindEntity);
        log.info("主插眼提醒记录已保存，remindId={}", mainRemindEntity.getRemindId());

        // 为其他用户创建提醒记录
        for (int i = 1; i < eyeUserIds.size(); i++) {
            EyeRemindEntity remindEntity = createRemindEntity(req, eyeUserIds.get(i));
            eyeRemindMapper.insertEyeRemind(remindEntity);
            log.info("为用户 {} 创建插眼提醒记录，remindId={}", eyeUserIds.get(i), remindEntity.getRemindId());
        }

        // 转换为主VO对象
        EyeRemindVO mainRemindVO = new EyeRemindVO();
        BeanUtils.copyProperties(mainRemindEntity, mainRemindVO);
        mainRemindVO.setRemindId(mainRemindEntity.getRemindId());
        mainRemindVO.setCreateTime(mainRemindEntity.getCreateTime());
        mainRemindVO.setIsRead(mainRemindEntity.getIsRead());

        // 设置目标内容信息
        setTargetContentInfo(mainRemindVO, req.getTargetType(), req.getTargetId());

        // 向所有插眼用户发送WebSocket通知
        broadcastRemindNotification(mainRemindVO, eyeUserIds, req.getSenderId());

        return mainRemindVO;
    }

    /**
     * 创建提醒实体
     */
    private EyeRemindEntity createRemindEntity(EyeRemindDTO req, Long receiverId) {
        EyeRemindEntity remindEntity = new EyeRemindEntity();
        remindEntity.setRemindId(IdWorker.getId());
        remindEntity.setSenderId(req.getSenderId());
        remindEntity.setSenderName(req.getSenderName());
        remindEntity.setSenderAvatar(req.getSenderAvatar());
        remindEntity.setReceiverId(receiverId);
        remindEntity.setTargetType(req.getTargetType());
        remindEntity.setTargetId(req.getTargetId());
        remindEntity.setContent(req.getContent());
        remindEntity.setLinkUrl(req.getLinkUrl());
        remindEntity.setIsRead(0); // 默认未读
        remindEntity.setStatus(0); // 正常状态
        remindEntity.setCreateTime(new Date());
        remindEntity.setUpdateTime(new Date());
        return remindEntity;
    }

    @Override
    public boolean validateSendPermission(Long userId, Integer targetType, Long targetId) {
        try {
            if (targetType == 1) {
                // 帖子类型：验证是否为帖子发布者
                ContentEntity content = contentMapper.selectById(targetId);
                return content != null && content.getUserId().equals(userId);
            } else if (targetType == 2) {
                // 评论类型：验证是否为评论发布者
                CommentEntity comment = commentMapper.selectById(targetId);
                return comment != null && comment.getUserId().equals(userId);
            }
            return false;
        } catch (Exception e) {
            log.error("验证发送权限时发生异常", e);
            return false;
        }
    }

    @Override
    public Long getUnreadEyeRemindCount(Long userId) {
        try {
            return eyeRemindMapper.selectUnreadCount(userId);
        } catch (Exception e) {
            log.error("获取未读插眼提醒数量失败", e);
            return 0L;
        }
    }

    @Override
    public List<EyeRemindVO> getEyeRemindList(Long userId) {
        try {
            return eyeRemindMapper.selectEyeRemindList(userId);
        } catch (Exception e) {
            log.error("获取插眼提醒列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public boolean markAsRead(Long remindId) {
        try {
            EyeRemindEntity updateEntity = new EyeRemindEntity();
            updateEntity.setRemindId(remindId);
            updateEntity.setIsRead(1); // 标记为已读
            updateEntity.setUpdateTime(new Date());

            return this.updateById(updateEntity);
        } catch (Exception e) {
            log.error("标记插眼提醒为已读失败", e);
            return false;
        }
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        try {
            LambdaQueryWrapper<EyeRemindEntity> updateWrapper = new LambdaQueryWrapper<>();
            updateWrapper.eq(EyeRemindEntity::getReceiverId, userId)
                         .eq(EyeRemindEntity::getIsRead, 0)  // 只更新未读消息
                         .eq(EyeRemindEntity::getStatus, 0); // 只更新正常状态

            EyeRemindEntity updateEntity = new EyeRemindEntity();
            updateEntity.setIsRead(1); // 标记为已读
            updateEntity.setUpdateTime(new Date());

            return this.update(updateEntity, updateWrapper);
        } catch (Exception e) {
            log.error("标记所有插眼提醒为已读失败", e);
            return false;
        }
    }

    @Override
    public boolean clearAllEyeReminds(Long userId) {
        try {
            LambdaQueryWrapper<EyeRemindEntity> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(EyeRemindEntity::getReceiverId, userId)
                         .eq(EyeRemindEntity::getStatus, 0); // 只删除正常状态的消息

            return this.remove(deleteWrapper);
        } catch (Exception e) {
            log.error("清除所有插眼提醒失败", e);
            return false;
        }
    }

    /**
     * 设置目标内容信息
     */
    private void setTargetContentInfo(EyeRemindVO remindVO, Integer targetType, Long targetId) {
        try {
            if (targetType == 1) {
                // 帖子
                ContentEntity content = contentMapper.selectById(targetId);
                if (content != null) {
                    remindVO.setTargetTitle("帖子提醒");
                    remindVO.setTargetContent(content.getContent());
                }
            } else if (targetType == 2) {
                // 评论
                CommentEntity comment = commentMapper.selectById(targetId);
                if (comment != null) {
                    remindVO.setTargetTitle("评论提醒");
                    remindVO.setTargetContent(comment.getCoContent());
                }
            }
        } catch (Exception e) {
            log.error("设置目标内容信息时发生异常", e);
        }
    }

    /**
     * 广播提醒通知
     */
    private void broadcastRemindNotification(EyeRemindVO remindVO, List<Long> eyeUserIds, Long senderId) {
        log.info("开始广播插眼提醒通知，总共 {} 个用户需要通知", eyeUserIds.size());

        // 构造WebSocket消息
        Map<String, Object> messageObject = new HashMap<>();
        messageObject.put("type", "eye_remind");
        messageObject.put("data", remindVO);

        // 获取当前在线用户列表用于调试
        ConcurrentHashMap<String, WebSocketServer> onlineClients = WebSocketServer.getClients();
        log.info("当前在线用户数: {}, 在线用户列表: {}",
                 WebSocketServer.getOnlineCount().get(), onlineClients.keySet());

        int successCount = 0;
        int failCount = 0;
        int skipCount = 0;

        // 向每个插眼用户发送消息
        for (Long userId : eyeUserIds) {
            if (!userId.equals(senderId)) { // 不给自己发送
                String userIdStr = String.valueOf(userId);
                boolean isUserOnline = onlineClients.containsKey(userIdStr);

                log.info("准备向用户 {} 发送提醒，用户在线状态: {}", userId, isUserOnline ? "在线" : "离线");

                try {
                    WebSocketServer.sendEyeRemindNotification(remindVO, userIdStr);
                    log.info("✅ 成功向用户 {} 发送插眼提醒", userId);
                    successCount++;
                } catch (IOException e) {
                    log.error("❌ 向用户 {} 发送插眼提醒失败: {}", userId, e.getMessage());
                    failCount++;
                }
            } else {
                log.info("跳过给自己发送提醒: userId={}", userId);
                skipCount++;
            }
        }

        log.info("插眼提醒广播完成 - 成功: {}, 失败: {}, 跳过: {}, 总计: {}",
                 successCount, failCount, skipCount, eyeUserIds.size());
    }
}
