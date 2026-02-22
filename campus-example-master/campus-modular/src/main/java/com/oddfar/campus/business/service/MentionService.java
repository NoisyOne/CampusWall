package com.oddfar.campus.business.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oddfar.campus.business.domain.dto.MentionDTO;
import com.oddfar.campus.business.domain.entity.MentionEntity;
import com.oddfar.campus.business.domain.vo.MentionVO;
import com.oddfar.campus.common.domain.PageResult;
import java.util.List;

public interface MentionService extends IService<MentionEntity> {

    /**
     * 发送@消息通知
     * @param req @消息请求
     * @return 消息体
     */
    MentionVO send(MentionDTO req);

    /**
     * 获取未读@消息数量
     * @return 未读@消息数量
     */
    Long getUnreadMentionCount(Long userId);
    
    /**
     * 查询@消息列表
     * @param queryWrapper 查询条件
     * @return @消息列表
     */
    List<MentionVO> selectMentionVOList(LambdaQueryWrapper<MentionEntity> queryWrapper);
}