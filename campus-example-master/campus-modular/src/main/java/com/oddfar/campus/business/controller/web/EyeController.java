package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.service.EyeService;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import com.oddfar.campus.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 插眼功能控制器
 *
 * @author 致远
 */
@RestController
@RequestMapping("/campus/eye")
@ApiResource(name = "插眼功能", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class EyeController {

    @Autowired
    private EyeService eyeService;

    /**
     * 插眼操作
     * @param targetType 目标类型 1=帖子 2=评论
     * @param targetId 目标ID
     * @param commentId 评论ID（必填）
     * @param remark 备注内容（可选）
     * @return 操作结果
     */
    @PostMapping(value = "/insert", name = "插眼")
    public R insertEye(@RequestParam Integer targetType,
                      @RequestParam Long targetId,
                      @RequestParam Long commentId,
                      @RequestParam(required = false) String remark) {
        Long userId = SecurityUtils.getUserId();

        // 参数校验
        if (targetType == null || (targetType != 1 && targetType != 2)) {
            return R.error("目标类型参数错误，1=帖子，2=评论");
        }

        if (targetId == null || targetId <= 0) {
            return R.error("目标ID参数错误");
        }

        if (commentId == null || commentId <= 0) {
            return R.error("评论ID参数错误");
        }

        try {
            boolean result = eyeService.insertEye(userId, targetType, targetId, commentId, remark);
            if (result) {
                return R.ok("插眼成功");
            } else {
                return R.error("您已经插眼过了");
            }
        } catch (Exception e) {
            return R.error("插眼失败：" + e.getMessage());
        }
    }

    /**
     * 取消插眼
     * @param commentId 评论ID（唯一标识符）
     * @return 操作结果
     */
    @DeleteMapping(value = "/cancel", name = "取消插眼")
    public R cancelEye(@RequestParam Long commentId) {
        Long userId = SecurityUtils.getUserId();

        // 参数校验
        if (commentId == null || commentId <= 0) {
            return R.error("评论ID参数错误");
        }

        try {
            boolean result = eyeService.cancelEye(userId, commentId);
            if (result) {
                return R.ok("取消插眼成功");
            } else {
                return R.error("未找到对应的插眼记录");
            }
        } catch (Exception e) {
            return R.error("取消插眼失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户是否已对某目标插眼（供前端检查重复插眼使用）
     * @param targetType 目标类型 1=帖子 2=评论
     * @param targetId 目标ID
     * @return 插眼状态信息
     */
    @GetMapping(value = "/check", name = "检查插眼状态")
    public R checkEyeStatus(@RequestParam Integer targetType, @RequestParam Long targetId) {
        Long userId = SecurityUtils.getUserId();

        // 参数校验
        if (targetType == null || (targetType != 1 && targetType != 2)) {
            return R.error("目标类型参数错误，1=帖子，2=评论");
        }

        if (targetId == null || targetId <= 0) {
            return R.error("目标ID参数错误");
        }

        try {
            boolean isEyed = eyeService.isEyed(userId, targetType, targetId);
            return R.ok().put("isEyed", isEyed);
        } catch (Exception e) {
            return R.error("查询插眼状态失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户是否已对某目标插眼（符合前端SYNC_GUIDE规范的status接口）
     * @param targetType 目标类型 1=帖子 2=评论
     * @param targetId 目标ID
     * @return 插眼状态详细信息
     */
    @GetMapping(value = "/status", name = "查询插眼状态")
    public R getEyeStatus(@RequestParam Integer targetType, @RequestParam Long targetId) {
        Long userId = SecurityUtils.getUserId();

        // 参数校验
        if (targetType == null || (targetType != 1 && targetType != 2)) {
            return R.error("目标类型参数错误，1=帖子，2=评论");
        }

        if (targetId == null || targetId <= 0) {
            return R.error("目标ID参数错误");
        }

        try {
            boolean hasEye = eyeService.isEyed(userId, targetType, targetId);

            // 如果已插眼，获取备注信息
            String remark = null;
            if (hasEye) {
                remark = eyeService.getEyeRemark(userId, targetType, targetId);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("hasEye", hasEye);
            data.put("remark", remark);
            return R.ok().put("data", data);
        } catch (Exception e) {
            return R.error("查询插眼状态失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户的插眼列表（分页）
     * @param pageNum 页码，默认为1
     * @param pageSize 每页大小，默认为10
     * @return 插眼列表
     */
    @GetMapping(value = "/list", name = "获取插眼列表")
    public R getEyeList(@RequestParam(defaultValue = "1") Integer pageNum,
                        @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = SecurityUtils.getUserId();

        System.out.println("=== 插眼列表请求调试信息 ===");
        System.out.println("用户ID: " + userId);
        System.out.println("页码: " + pageNum);
        System.out.println("页面大小: " + pageSize);

        try {
            com.oddfar.campus.common.domain.PageResult<com.oddfar.campus.business.domain.vo.EyeDetailVo> eyeDetailList =
                    eyeService.getEyeDetailList(userId, pageNum, pageSize);

            return R.ok().put("data", eyeDetailList);
        } catch (Exception e) {
            System.err.println("获取插眼详情列表异常: " + e.getMessage());
            e.printStackTrace();
            return R.error("获取插眼详情列表失败：" + e.getMessage());
        }
    }
}
