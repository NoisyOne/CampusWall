package com.oddfar.campus.framework.service.impl;

import com.oddfar.campus.framework.api.file.OssFileUploadUtils;
import com.oddfar.campus.framework.service.AliyunOssService;
import com.oddfar.campus.framework.service.ChunkRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 阿里云OSS服务实现类
 */
@Service
public class AliyunOssServiceImpl implements AliyunOssService {
    
    @Autowired
    private ChunkRecordService chunkRecordService;
    
    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        return OssFileUploadUtils.upload(file);
    }
    
    @Override
    public String uploadAvatar(MultipartFile file, Long userId) throws Exception {
        return OssFileUploadUtils.uploadAvatar(file, userId);
    }
    
    @Override
    public String uploadPostPicture(MultipartFile file, Long userId) throws Exception {
        return OssFileUploadUtils.uploadPostPicture(file, userId);
    }
    
    @Override
    public String uploadPostVideo(MultipartFile file, Long userId) throws Exception {
        return OssFileUploadUtils.uploadPostVideo(file, userId);
    }
    
    @Override
    public OssFileUploadUtils.InitResult initMultipartUpload(String fileName) throws Exception {
        return OssFileUploadUtils.initMultipartUpload(fileName);
    }
    
    @Override
    public OssFileUploadUtils.InitResult initAvatarMultipartUpload(String fileName, Long userId) throws Exception {
        return OssFileUploadUtils.initAvatarMultipartUpload(fileName, userId);
    }
    
    @Override
    public OssFileUploadUtils.InitResult initPostPictureMultipartUpload(String fileName, Long userId) throws Exception {
        return OssFileUploadUtils.initPostPictureMultipartUpload(fileName, userId);
    }
    
    @Override
    public OssFileUploadUtils.InitResult initPostVideoMultipartUpload(String fileName, Long userId) throws Exception {
        return OssFileUploadUtils.initPostVideoMultipartUpload(fileName, userId);
    }
    
    @Override
    public void uploadPart(String uploadId, String objectName, int partNumber, byte[] data) throws Exception {
        OssFileUploadUtils.uploadPart(uploadId, objectName, partNumber, data);
        // 记录已上传的分片
        chunkRecordService.recordUploadedChunk(uploadId, partNumber);
    }
    
    @Override
    public String completeMultipartUpload(String uploadId, String objectName, int partCount) throws Exception {
        String url = OssFileUploadUtils.completeMultipartUpload(uploadId, objectName, partCount);
        // 清理分片记录
        chunkRecordService.clearChunkRecord(uploadId);
        return url;
    }
    
    @Override
    public InputStream loadFile(String objectName) throws Exception {
        return OssFileUploadUtils.loadFile(objectName);
    }
    
    @Override
    public InputStream loadAvatar(Long userId, String fileName) throws Exception {
        return OssFileUploadUtils.loadAvatar(userId, fileName);
    }
    
    @Override
    public InputStream loadPostPicture(Long userId, String fileName) throws Exception {
        return OssFileUploadUtils.loadPostPicture(userId, fileName);
    }
    
    @Override
    public InputStream loadPostVideo(Long userId, String fileName) throws Exception {
        return OssFileUploadUtils.loadPostVideo(userId, fileName);
    }
    
    @Override
    public boolean doesFileExist(String objectName) throws Exception {
        return OssFileUploadUtils.doesFileExist(objectName);
    }
}