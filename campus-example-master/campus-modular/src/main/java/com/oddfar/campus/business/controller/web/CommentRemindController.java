package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.domain.dto.CommentRemindDTO;
import com.oddfar.campus.business.domain.vo.CommentRemindVO;
import com.oddfar.campus.business.service.CommentRemindService;
import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评论提醒Controller
 */
@Slf4j
@RestController
@RequestMapping("campus/comment/remind")
@Api(tags = "评论提醒管理")
public class CommentRemindController {

    @Autowired
    private CommentRemindService commentRemindService;

    @PostMapping("/send")
    @ApiOperation("发送评论提醒")
    @Anonymous
    public R sendCommentRemind(@RequestBody @Valid CommentRemindDTO req) {
        try {
            log.info("接收到评论提醒请求: senderId={}, commentId={}, parentCommentId={}",
                     req.getSenderId(), req.getCommentId(), req.getParentCommentId());

            CommentRemindVO result = commentRemindService.sendCommentRemind(req);

            return R.ok().put("data", result);
        } catch (Exception e) {
            log.error("发送评论提醒失败", e);
            return R.error(e.getMessage());
        }
    }

    @GetMapping("/unreadCount")
    @ApiOperation("获取未读评论提醒数量")
    @Anonymous
    public R getUnreadCommentRemindCount(@RequestParam Long userId) {
        try {
            long count = commentRemindService.getUnreadCommentRemindCount(userId);
            return R.ok().put("count", count);
        } catch (Exception e) {
            log.error("获取未读评论提醒数量失败", e);
            return R.error("获取失败");
        }
    }

    @GetMapping("/list")
    @ApiOperation("获取评论提醒列表")
    @Anonymous
    public R getCommentRemindList(@RequestParam Long userId) {
        try {
            List<CommentRemindVO> remindList = commentRemindService.getCommentRemindList(userId);
            return R.ok().put("data", remindList);
        } catch (Exception e) {
            log.error("获取评论提醒列表失败", e);
            return R.error("获取失败");
        }
    }

    @PutMapping("/read")
    @ApiOperation("标记评论提醒为已读")
    @Anonymous
    public R markCommentRemindAsRead(@RequestParam Long remindId) {
        try {
            boolean success = commentRemindService.markAsRead(remindId);
            if (success) {
                return R.ok("评论提醒已标记为已读");
            } else {
                return R.error("标记失败");
            }
        } catch (Exception e) {
            log.error("标记评论提醒为已读失败", e);
            return R.error("操作失败");
        }
    }

    @PutMapping("/readAll")
    @ApiOperation("标记所有评论提醒为已读")
    @Anonymous
    public R markAllCommentRemindsAsRead(@RequestParam Long userId) {
        try {
            boolean success = commentRemindService.markAllAsRead(userId);
            if (success) {
                return R.ok("所有评论提醒已标记为已读");
            } else {
                return R.error("标记失败");
            }
        } catch (Exception e) {
            log.error("标记所有评论提醒为已读失败", e);
            return R.error("操作失败");
        }
    }

    @DeleteMapping("/clearAll")
    @ApiOperation("清除所有评论提醒")
    @Anonymous
    public R clearAllCommentReminds(@RequestParam Long userId) {
        try {
            boolean success = commentRemindService.clearAllCommentReminds(userId);
            if (success) {
                return R.ok("所有评论提醒已清除");
            } else {
                return R.error("清除失败");
            }
        } catch (Exception e) {
            log.error("清除所有评论提醒失败", e);
            return R.error("操作失败");
        }
    }

    @GetMapping("/test")
    @ApiOperation("测试接口连通性")
    @Anonymous
    public R testConnection() {
        return R.ok("评论提醒服务运行正常");
    }
}