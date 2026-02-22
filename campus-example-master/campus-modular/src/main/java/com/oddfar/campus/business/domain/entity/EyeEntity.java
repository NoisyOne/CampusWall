package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("campus_eye")
public class EyeEntity {
    @TableId(type = IdType.AUTO)
    private Long commentId;
    
    private Long userId;
    
    private Integer targetType;
    
    private Long targetId;
    
    private Integer isNotify;
    
    private Integer isCancel;
    
    private Date createTime;
    
    private String remark;
}