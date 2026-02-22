package com.oddfar.campus.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oddfar.campus.business.domain.entity.UserEntity;
import com.oddfar.campus.business.domain.vo.UserVo;

import cn.hutool.db.PageResult;

public interface UserService extends IService<UserEntity> {
    PageResult<UserVo> searchUser(String keyword);

    com.oddfar.campus.common.domain.PageResult<UserEntity> searchUserForMention(String keyword, Integer pageNum,
            Integer pageSize);
}
