package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.domain.dto.EyeRemindDTO;
import com.oddfar.campus.business.domain.vo.EyeRemindVO;
import com.oddfar.campus.business.mapper.EyeRemindMapper;
import com.oddfar.campus.business.service.EyeRemindService;
import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 插眼提醒控制器
 */
@Slf4j
@RestController
@RequestMapping("campus/eye/remind")
@Api(tags = "插眼提醒管理")
public class EyeRemindController {

    @Autowired
    private EyeRemindService eyeRemindService;
    
    @Autowired
    private EyeRemindMapper eyeRemindMapper;

    @PostMapping("/send")
    @ApiOperation("发送插眼提醒")
    @Anonymous
    public R sendEyeRemind(@RequestBody @Valid EyeRemindDTO req) {
        try {
            log.info("接收到插眼提醒请求: senderId={}, targetType={}, targetId={}",
                     req.getSenderId(), req.getTargetType(), req.getTargetId());

            EyeRemindVO result = eyeRemindService.sendEyeRemind(req);

            return R.ok().put("data", result);
        } catch (Exception e) {
            log.error("发送插眼提醒失败", e);
            return R.error(e.getMessage());
        }
    }

    @GetMapping("/unreadCount")
    @ApiOperation("获取未读插眼提醒数量")
    @Anonymous
    public R getUnreadEyeRemindCount(@RequestParam Long userId) {
        try {
            long count = eyeRemindService.getUnreadEyeRemindCount(userId);
            return R.ok().put("count", count);
        } catch (Exception e) {
            log.error("获取未读插眼提醒数量失败", e);
            return R.error("获取失败");
        }
    }

    @GetMapping("/list")
    @ApiOperation("获取插眼提醒列表")
    @Anonymous
    public R getEyeRemindList(@RequestParam Long userId) {
        try {
            List<EyeRemindVO> remindList = eyeRemindService.getEyeRemindList(userId);
            return R.ok().put("data", remindList);
        } catch (Exception e) {
            log.error("获取插眼提醒列表失败", e);
            return R.error("获取失败");
        }
    }

    @PutMapping("/read")
    @ApiOperation("标记插眼提醒为已读")
    @Anonymous
    public R markEyeRemindAsRead(@RequestParam Long remindId) {
        try {
            boolean success = eyeRemindService.markAsRead(remindId);
            if (success) {
                return R.ok("插眼提醒已标记为已读");
            } else {
                return R.error("标记失败");
            }
        } catch (Exception e) {
            log.error("标记插眼提醒为已读失败", e);
            return R.error("操作失败");
        }
    }

    @PutMapping("/readAll")
    @ApiOperation("标记所有插眼提醒为已读")
    @Anonymous
    public R markAllEyeRemindsAsRead(@RequestParam Long userId) {
        try {
            boolean success = eyeRemindService.markAllAsRead(userId);
            if (success) {
                return R.ok("所有插眼提醒已标记为已读");
            } else {
                return R.error("标记失败");
            }
        } catch (Exception e) {
            log.error("标记所有插眼提醒为已读失败", e);
            return R.error("操作失败");
        }
    }

    @DeleteMapping("/clearAll")
    @ApiOperation("清除所有插眼提醒")
    @Anonymous
    public R clearAllEyeReminds(@RequestParam Long userId) {
        try {
            boolean success = eyeRemindService.clearAllEyeReminds(userId);
            if (success) {
                return R.ok("所有插眼提醒已清除");
            } else {
                return R.error("清除失败");
            }
        } catch (Exception e) {
            log.error("清除所有插眼提醒失败", e);
            return R.error("操作失败");
        }
    }

    @GetMapping("/test")
    @ApiOperation("测试接口连通性")
    @Anonymous
    public R testConnection() {
        return R.ok("插眼提醒服务运行正常");
    }
    
    @GetMapping("/debug/targetUsers")
    @ApiOperation("调试：根据目标查询插眼用户")
    @Anonymous
    public R getTargetEyeUsers(@RequestParam Integer targetType, 
                              @RequestParam Long targetId) {
        try {
            List<Long> eyeUserIds = eyeRemindMapper.selectEyeUserIdsByTarget(targetType, targetId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("targetType", targetType);
            result.put("targetId", targetId);
            result.put("eyeUserCount", eyeUserIds != null ? eyeUserIds.size() : 0);
            result.put("eyeUserIds", eyeUserIds);
            
            return R.ok().put("data", result);
        } catch (Exception e) {
            log.error("调试查询插眼用户失败", e);
            return R.error("查询失败: " + e.getMessage());
        }
    }
}
