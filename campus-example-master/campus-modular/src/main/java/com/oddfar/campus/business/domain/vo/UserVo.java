package com.oddfar.campus.business.domain.vo;

import lombok.Data;

@Data
public class UserVo {
    private static final long serialVersionUID = 1L;

    private Long user_id;

    private String nick_name;

    private String avatar;
    
}
