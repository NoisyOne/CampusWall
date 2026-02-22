package com.oddfar.campus.business.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class UserOnlineStatusDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    private String userName;
    
    private String nickName;
    
    private String avatar;
    
    private Integer onlineStatus; // 0离线，1在线
    
    private String lastOnlineTime;
    
    private String lastOfflineTime;
}