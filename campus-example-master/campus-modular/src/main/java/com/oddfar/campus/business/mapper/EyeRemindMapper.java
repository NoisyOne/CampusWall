package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.EyeRemindEntity;
import com.oddfar.campus.business.domain.vo.EyeRemindVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 插眼提醒Mapper接口
 */
@Mapper
public interface EyeRemindMapper extends BaseMapper<EyeRemindEntity> {
    
    /**
     * 根据目标类型和目标ID查询所有插眼用户ID
     * @param targetType 目标类型
     * @param targetId 目标ID
     * @return 插眼用户ID列表
     */
    List<Long> selectEyeUserIdsByTarget(@Param("targetType") Integer targetType, 
                                       @Param("targetId") Long targetId);
    
    /**
     * 插入插眼提醒记录
     * @param eyeRemindEntity 插眼提醒实体
     * @return 影响行数
     */
    int insertEyeRemind(EyeRemindEntity eyeRemindEntity);
    
    /**
     * 查询用户未读插眼提醒数量
     * @param receiverId 接收者ID
     * @return 未读数量
     */
    Long selectUnreadCount(@Param("receiverId") Long receiverId);
    
    /**
     * 查询用户的插眼提醒列表
     * @param receiverId 接收者ID
     * @return 提醒列表
     */
    List<EyeRemindVO> selectEyeRemindList(@Param("receiverId") Long receiverId);
}