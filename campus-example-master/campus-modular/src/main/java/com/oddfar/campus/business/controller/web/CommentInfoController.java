package com.oddfar.campus.business.controller.web;

import cn.hutool.core.bean.BeanUtil;
import com.oddfar.campus.business.domain.entity.CommentEntity;
import com.oddfar.campus.business.domain.vo.CommentVo;
import com.oddfar.campus.business.domain.vo.MyCommentListVo;
import com.oddfar.campus.business.domain.vo.ToCommentVo;
import com.oddfar.campus.business.service.CommentService;
import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import com.oddfar.campus.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/campus")
@ApiResource(name = "评论api", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class CommentInfoController {
    @Autowired
    private CommentService commentService;


    /**
     * 查询一级评论
     */
    @Anonymous
    @GetMapping(value = "/getOneLevelComment", name = "查询一级评论")
    public R getOneLevelComment(CommentEntity commentEntity) {
        PageResult<CommentVo> commentVos = commentService.selectOneLevel(commentEntity);
        R r = new R();
        r.put(commentVos);
        r.put("allTotal", commentService.selectCommentCount(commentEntity.getContentId()));
        return r;
    }

    /**
     * 获取评论数
     */
    @Anonymous
    @GetMapping(value = "/getCommentCount", name = "获取评论数")
    public R getCommentCount(Long cid) {
        Long totalCount = commentService.selectCommentCount(cid);
        return R.ok().put("totalCount", totalCount);
    }

    /**
     * 分页查询一级评论的子评论
     */
    @Anonymous
    @GetMapping(value = "/getCommentChildren", name = "分页查询一级评论的子评论")
    public R getCommentChildren(CommentEntity commentEntity) {
        PageResult<CommentVo> commentVos = commentService.selectOneLevelChild(commentEntity);
        return R.ok().put(commentVos);
    }

    /**
     * 查询一级评论的子评论
     */
    @Anonymous
    @GetMapping(value = "/getCommentChildrenList", name = "查询一级评论的子评论")
    public R getCommentChildrenList(Long commentId) {
        List<CommentVo> commentVos = commentService.selectOneLevelChildList(commentId);
        return R.ok(commentVos);
    }


    /**
     * 分页查询自己发布或回复的评论列表
     */
    @PreAuthorize("@ss.resourceAuth()")
    @GetMapping(value = "getOwnComment", name = "分页查询自己发布或回复的评论列表")
    public R getOwnCommentList() {
        PageUtils.startPage(5);
        List<CommentVo> commentVos = commentService.selectOwnComment();
        //封装分页数据
        PageResult pageResult = PageUtils.getPageResult(commentVos);
        return R.ok().put(pageResult);
    }

    /**
     * 添加评论
     */
    @PostMapping(value = "/toComment", name = "添加评论")
    public R toComment(@RequestBody @Validated ToCommentVo toCommentVo) {
        CommentEntity commentEntity = new CommentEntity();
        BeanUtil.copyProperties(toCommentVo, commentEntity);
        Long commentId = commentService.insertComment(commentEntity);
        return Objects.requireNonNull(R.ok().put("commentId", commentId).put("coContent", commentEntity.getCoContent()));
    }

    /**
     * 查询评论详细信息
     */
    @Anonymous()
    @GetMapping(value = "/getComment", name = "添加评论")
    public R getComment(Long commentId) {

        return R.ok(commentService.selectCommentVo(commentId));
    }


    /**
     * 删除自己的评论
     */
    @Transactional
    @PreAuthorize("@ss.resourceAuth()")
    @PostMapping(value = "/delOwnComment", name = "删除自己的评论")
    public R delOwnComment(Long commentId) {
        return R.ok(commentService.delOwnComment(commentId));
    }

    /**
     * 获取我的评论列表（分页）
     * @param pageNum 页码，默认为1
     * @param pageSize 每页大小，默认为10
     * @return 我的评论列表
     */
    @GetMapping(value = "/myComments", name = "获取我的评论列表")
    public R getMyCommentList(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = SecurityUtils.getUserId();

        System.out.println("=== 我的评论列表请求调试信息 ===");
        System.out.println("用户ID: " + userId);
        System.out.println("页码: " + pageNum);
        System.out.println("页面大小: " + pageSize);

        try {
            PageResult<MyCommentListVo> myCommentList =
                    commentService.getMyCommentList(userId, pageNum, pageSize);

            return R.ok().put("data", myCommentList);
        } catch (Exception e) {
            System.err.println("获取我的评论列表异常: " + e.getMessage());
            e.printStackTrace();
            return R.error("获取我的评论列表失败：" + e.getMessage());
        }
    }
}
