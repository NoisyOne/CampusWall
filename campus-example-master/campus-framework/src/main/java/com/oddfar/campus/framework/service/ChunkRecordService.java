package com.oddfar.campus.framework.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 分片上传记录服务
 * 用于实现断点续传功能
 */
@Service
public class ChunkRecordService {

    private static final Logger log = LoggerFactory.getLogger(ChunkRecordService.class);

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 记录已上传的分片
     *
     * @param uploadId   上传ID
     * @param partNumber 分片编号
     */
    public void recordUploadedChunk(String uploadId, int partNumber) {
        try {
            String key = "upload:chunks:" + uploadId;
            redisTemplate.opsForSet().add(key, partNumber);
            redisTemplate.expire(key, 24, TimeUnit.HOURS); // 设置24小时过期
        } catch (Exception e) {
            // Redis操作失败不应该影响主流程
            log.warn("记录分片上传信息到Redis失败: {}", e.getMessage());
        }
    }

    /**
     * 获取已上传的分片列表
     *
     * @param uploadId 上传ID
     * @return 已上传的分片编号集合
     */
    public Set<Integer> getUploadedChunks(String uploadId) {
        try {
            String key = "upload:chunks:" + uploadId;
            Set<Object> members = redisTemplate.opsForSet().members(key);
            if (members != null) {
                return members.stream()
                        .map(obj -> Integer.parseInt(obj.toString()))
                        .collect(Collectors.toSet());
            }
        } catch (Exception e) {
            log.warn("从Redis获取已上传分片信息失败: {}", e.getMessage());
        }
        return new HashSet<>();
    }

    /**
     * 清理分片记录
     *
     * @param uploadId 上传ID
     */
    public void clearChunkRecord(String uploadId) {
        try {
            String key = "upload:chunks:" + uploadId;
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("清理分片记录失败: {}", e.getMessage());
        }
    }
}