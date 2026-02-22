package com.oddfar.campus.business.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oddfar.campus.business.domain.dto.TestDTO;
import com.oddfar.campus.business.domain.entity.MentionEntity;
import com.oddfar.campus.business.domain.vo.MentionVO;
import jdk.nashorn.internal.runtime.options.LoggingOption;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import java.util.List;
import java.util.Objects;

import com.oddfar.campus.business.domain.dto.MentionDTO;
import com.oddfar.campus.business.service.MentionService;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.business.domain.dto.UserOnlineStatusDTO;
import com.oddfar.campus.business.service.UserOnlineStatusService;
import com.oddfar.campus.common.annotation.Anonymous;

import javax.validation.Valid;

// Controller
@RestController
@RequestMapping("/api/mention")
@Api(tags = "Mention")
@Anonymous
public class MentionController {

    private final MentionService mentionService;
    private final UserOnlineStatusService userOnlineStatusService;

    public MentionController(MentionService mentionService, UserOnlineStatusService userOnlineStatusService) {
        this.mentionService = mentionService;
        this.userOnlineStatusService = userOnlineStatusService;
    }

    @PostMapping("/send")
    @ApiOperation("发送@消息")
    @Anonymous
    public R sendMentionNotification(@RequestBody @Validated MentionDTO notification) {
        System.out.println("接收的 DTO: " + notification);
        MentionVO mentionVO = mentionService.send(notification);
        return R.ok().put("data", mentionVO);
    }

    /*@PostMapping("/simple")
    @ApiOperation("测试简单数据")
    @Anonymous
    public R testSimple(@RequestBody TestDTO dto) {
        System.out.println("接收的 DTO: " + dto); // 打印 dto，看是否有值
        return R.ok().put("data", dto);
    }*/

    @PostMapping("/online")
    @ApiOperation("用户上线通知")
    public R userOnline(@RequestParam String userID) {
        Long userId = Long.parseLong(userID);
        boolean success = userOnlineStatusService.userOnline(userId);
        return success ? R.ok() : R.error("用户上线失败");
    }

    @PostMapping("/offline")
    @ApiOperation("用户离线通知")
    public R userOffline(@RequestParam String userID) {
        Long userId = Long.parseLong(userID);
        boolean success = userOnlineStatusService.userOffline(userId);
        return success ? R.ok() : R.error("用户离线失败");
    }

    @GetMapping("/status/{userId}")
    @ApiOperation("获取用户在线状态")
    public R getUserOnlineStatus(@PathVariable Long userId) {
        UserOnlineStatusDTO status = userOnlineStatusService.getUserOnlineStatus(userId);
        return R.ok().put("data", status);
    }

    @GetMapping("/unreadCount")
    @ApiOperation("获取未读@消息数量")
    public R getUnreadMentionCount(@RequestParam Long userId) {
        long count = mentionService.getUnreadMentionCount(userId);
        return R.ok().put("count", count);
    }

    @GetMapping("/list")
    @ApiOperation("获取@消息列表")
    public R getMentionNotifications(@RequestParam Long userId) {
        LambdaQueryWrapper<MentionEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MentionEntity::getReceiverId, userId).eq(MentionEntity::getMessageType, "mention");
        queryWrapper.orderByDesc(MentionEntity::getCreatedAt);

        List<MentionVO> mentionList = mentionService.selectMentionVOList(queryWrapper);
        for(MentionVO mention : mentionList){
            System.out.println("接收的 mention: " + mention);
        }
        return R.ok().put("data", mentionList);
    }

    @PutMapping("/read")
    @ApiOperation("标记@消息为已读")
    public R markNotificationAsRead(@RequestParam Long mentionId) {
        // 查询要更新的消息是否存在
        MentionEntity mention = mentionService.getById(mentionId);
        if (mention == null) {
            return R.error("@消息不存在");
        }
        
        // 更新消息状态为已读
        MentionEntity updateEntity = new MentionEntity();
        updateEntity.setMentionId(mentionId);
        updateEntity.setIsRead(1); // 标记为已读
        
        boolean success = mentionService.updateById(updateEntity);
        
        if (success) {
            return R.ok("@消息已标记为已读");
        } else {
            return R.error("标记失败");
        }
    }

    @PutMapping("/readAll")
    @ApiOperation("标记所有@消息为已读")
    public R markAllNotificationsAsRead(@RequestParam Long userId) {
        // 创建更新条件，将指定用户的所有未读@消息标记为已读
        LambdaQueryWrapper<MentionEntity> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(MentionEntity::getReceiverId, userId)
                     .eq(MentionEntity::getIsRead, 0)  // 只更新未读消息
                     .eq(MentionEntity::getMessageType, "mention"); // 只更新@消息类型

        // 创建更新实体
        MentionEntity updateEntity = new MentionEntity();
        updateEntity.setIsRead(1); // 标记为已读

        // 执行批量更新
        boolean success = mentionService.update(updateEntity, updateWrapper);

        if (success) {
            return R.ok("所有@消息已标记为已读");
        } else {
            return R.error("标记失败");
        }
    }

    @DeleteMapping("/clearAll")
    @ApiOperation("清除所有@消息")
    public R clearAllNotifications(@RequestParam Long userId) {
        // 创建删除条件，将指定用户所有的@消息删除
        LambdaQueryWrapper<MentionEntity> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(MentionEntity::getReceiverId, userId)
                     .eq(MentionEntity::getMessageType, "mention"); // 只删除@消息类型

        // 执行批量删除
        boolean success = mentionService.remove(deleteWrapper);

        if (success) {
            return R.ok("所有@消息已删除");
        }
        return null;
    }
}
