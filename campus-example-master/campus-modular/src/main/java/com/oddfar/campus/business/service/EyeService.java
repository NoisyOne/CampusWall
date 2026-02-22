package com.oddfar.campus.business.service;

import com.oddfar.campus.business.domain.entity.EyeEntity;
import com.oddfar.campus.business.domain.vo.EyeDetailVo;
import com.oddfar.campus.common.domain.PageResult;

import java.util.List;

/**
 * 插眼服务接口
 *
 * @author 致远
 */
public interface EyeService {

    /**
     * 插眼操作
     * @param userId 用户ID
     * @param targetType 目标类型 1=帖子 2=评论
     * @param targetId 目标ID
     * @param commentId 评论ID
     * @param remark 备注内容（可选）
     * @return true表示插眼成功，false表示已插眼过
     */
    boolean insertEye(Long userId, Integer targetType, Long targetId, Long commentId, String remark);

    /**
     * 取消插眼
     * @param userId 用户ID
     * @param commentId 评论ID（唯一标识符）
     * @return true表示取消成功，false表示未找到记录
     */
    boolean cancelEye(Long userId, Long commentId);

    /**
     * 检查用户是否已对某目标插眼
     * @param userId 用户ID
     * @param targetType 目标类型 1=帖子 2=评论
     * @param targetId 目标ID
     * @return true表示已插眼，false表示未插眼
     */
    boolean isEyed(Long userId, Integer targetType, Long targetId);

    /**
     * 获取用户的插眼列表
     * @param userId 用户ID
     * @param targetType 目标类型 1=帖子 2=评论
     * @return 插眼列表
     */
    List<EyeEntity> getEyeList(Long userId, Integer targetType);

    /**
     * 获取用户的插眼列表（分页）
     * @param userId 用户ID
     * @param targetType 目标类型 1=帖子 2=评论
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页插眼列表
     */
    PageResult<EyeEntity> getEyeList(Long userId, Integer targetType, Integer pageNum, Integer pageSize);

    /**
     * 获取用户的插眼详情列表（分页）
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页插眼详情列表
     */
    PageResult<EyeDetailVo> getEyeDetailList(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取用户对指定目标的插眼备注
     * @param userId 用户ID
     * @param targetType 目标类型 1=帖子 2=评论
     * @param targetId 目标ID
     * @return 备注内容，如果未插眼则返回null
     */
    String getEyeRemark(Long userId, Integer targetType, Long targetId);
}