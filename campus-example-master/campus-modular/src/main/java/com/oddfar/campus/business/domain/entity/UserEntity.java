package com.oddfar.campus.business.domain.entity;

import java.sql.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("sys_user") // 或者你的实际表名
public class UserEntity {
    @TableId("user_id")
    private Long userId;
    
    @TableField("user_name")
    private String userName;
    
    @TableField("nick_name")
    private String nickName;
    
    private String avatar;

    private String status;
    
    @TableField("login_date")
    private Date loginDate;
    
    @TableField("create_time")
    private Date createTime;

}