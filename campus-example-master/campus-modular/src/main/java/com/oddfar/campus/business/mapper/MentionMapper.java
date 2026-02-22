package com.oddfar.campus.business.mapper;

import com.oddfar.campus.business.domain.entity.MentionEntity;
import com.oddfar.campus.common.core.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MentionMapper extends BaseMapperX<MentionEntity> {
    /**
     * 插入@消息通知
     *
     * @param mention @消息
     */
    void insertMention(@Param("mention") MentionEntity mention);
}
