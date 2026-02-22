package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.R;

import cn.hutool.core.lang.Console;

import com.oddfar.campus.business.domain.entity.UserEntity;
import com.oddfar.campus.business.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户公开接口控制器
 * 处理普通用户可访问的公开接口（如@功能的用户搜索）
 */
@RestController
@RequestMapping("/user/public")
@Api(tags = "用户公开接口")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 搜索用户（用于@功能）
     * 无需管理员权限，普通用户可访问
     */
    @GetMapping("/search")
    @ApiOperation("搜索用户（用于@功能）")
    public R searchUser(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "5") Integer pageSize) {
        Console.log("keyword:"+keyword);
        // 调用服务层方法执行搜索
        PageResult<UserEntity> pageResult = userService.searchUserForMention(keyword, pageNum, pageSize);
        return R.ok().put("rows", pageResult.getRows()).put("total", pageResult.getTotal());
    }
}
