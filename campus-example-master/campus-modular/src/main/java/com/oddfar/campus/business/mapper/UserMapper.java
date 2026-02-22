package com.oddfar.campus.business.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.oddfar.campus.business.domain.entity.UserEntity;
import com.oddfar.campus.common.core.BaseMapperX;

@Mapper
public interface UserMapper extends BaseMapperX<UserEntity> {
    
}
