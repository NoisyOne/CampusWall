package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.dto.MentionDTO;
import com.oddfar.campus.business.domain.entity.MentionEntity;
import com.oddfar.campus.business.domain.vo.MentionVO;
import com.oddfar.campus.business.mapper.MentionMapper;
import com.oddfar.campus.business.service.MentionService;
import com.oddfar.campus.framework.websocket.WebSocketServer;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author 张家源
 * @description 针对表【mention(提及信息表)】的数据库操作Service实现
 */
@Service
public class MentionServiceImpl extends ServiceImpl<MentionMapper, MentionEntity> implements MentionService {

    @Autowired
    private MentionMapper mentionMapper;

    @Override
    public MentionVO send(MentionDTO req) {
        // 创建@消息通知
        MentionEntity mention = new MentionEntity();
        mention.setMentionId(IdWorker.getId());
        mention.setSenderId(req.getSenderId());
        mention.setSenderName(req.getSenderName());
        mention.setSenderAvatar(req.getSenderAvatar());
        mention.setReceiverId(req.getReceiverId());
        mention.setReceiverName(req.getReceiverName());
        mention.setContentType(req.getContentType());
        mention.setMessageType(req.getMessageType());
        mention.setContentId(req.getContentId());
        mention.setCommentId(req.getCommentId());
        mention.setContent(req.getContent());
        mention.setIsRead(0); // 默认未读
        mention.setCreatedAt(new Date());

        // 使用自定义Mapper方法保存到数据库
        mentionMapper.insertMention(mention);

        // 转换为VO对象返回
        MentionVO mentionVO = new MentionVO();
        mentionVO.setId(mention.getMentionId());
        mentionVO.setSenderId(mention.getSenderId());
        mentionVO.setSenderName(mention.getSenderName());
        mentionVO.setSenderAvatar(mention.getSenderAvatar());
        mentionVO.setReceiverId(mention.getReceiverId());
        mentionVO.setReceiverName(mention.getReceiverName());
        mentionVO.setContentType(mention.getContentType());
        mentionVO.setContentId(mention.getContentId());
        mentionVO.setCommentId(mention.getCommentId());
        mentionVO.setContent(mention.getContent());
        mentionVO.setIsRead(mention.getIsRead());
        mentionVO.setCreateTime(mention.getCreatedAt());

        // 通过WebSocket发送实时通知
        try {
            WebSocketServer.sendMentionNotification(mentionVO, String.valueOf(req.getReceiverId()));
        } catch (IOException e) {
            // 记录日志但不中断主流程
            e.printStackTrace();
        }

        return mentionVO;
    }

    @Override
    public Long getUnreadMentionCount(Long userId){
        // 查询指定用户未读消息数量
        return this.baseMapper.selectCount(new LambdaQueryWrapper<MentionEntity>()
                .eq(MentionEntity::getReceiverId, userId)
                .eq(MentionEntity::getIsRead, 0));
    }

    @Override
    public List<MentionVO> selectMentionVOList(LambdaQueryWrapper<MentionEntity> queryWrapper) {
        // 执行查询
        List<MentionEntity> entityList = this.baseMapper.selectList(queryWrapper);

        // 转换为VO对象
        List<MentionVO> voList = new ArrayList<>();
        for (MentionEntity entity : entityList) {
            MentionVO vo = new MentionVO();
            BeanUtils.copyProperties(entity, vo);
            // 手动映射属性
            vo.setId(entity.getMentionId());
            vo.setCreateTime(entity.getCreatedAt());
            voList.add(vo);
        }

        return voList;
    }
}
