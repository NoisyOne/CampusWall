package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.common.domain.PageResult;

import cn.hutool.core.lang.Console;

import com.oddfar.campus.business.domain.entity.UserEntity;
import com.oddfar.campus.business.domain.vo.UserVo;
import com.oddfar.campus.business.mapper.UserMapper;
import com.oddfar.campus.business.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements UserService {

    @Override
    public PageResult<UserEntity> searchUserForMention(String keyword, Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<UserEntity> page = new Page<>(pageNum, pageSize);
        
        // 构建查询条件
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        
        // 只查询状态正常的用户
        queryWrapper.eq("status", 0);
        
        // 如果有关键词，匹配用户名或昵称（模糊查询）
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("nick_name", keyword)
                    .or()
                    .like("user_name", keyword));
        }
        
        // 按用户活跃度或注册时间排序（根据实际需求调整）
        queryWrapper.orderByDesc("login_date")
                   .orderByDesc("create_time");
        
        // 执行分页查询
        IPage<UserEntity> iPage = baseMapper.selectPage(page, queryWrapper);

        // 封装分页结果
        return new PageResult<>(iPage.getRecords(),iPage.getTotal());
    }

    @Override
    public cn.hutool.db.PageResult<UserVo> searchUser(String keyword) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'searchUser'");
    }
}
