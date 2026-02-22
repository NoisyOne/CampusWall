package com.oddfar.campus.framework.service;

import com.oddfar.campus.framework.api.file.OssFileUploadUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Map;
import java.util.Set;

/**
 * 阿里云OSS服务接口
 */
public interface AliyunOssService {
    
    /**
     * 上传文件到OSS
     * @param file 文件
     * @return 文件访问URL
     * @throws Exception 异常
     */
    String uploadFile(MultipartFile file) throws Exception;
    
    /**
     * 上传头像文件
     * @param file 文件
     * @param userId 用户ID
     * @return 文件访问URL
     * @throws Exception 异常
     */
    String uploadAvatar(MultipartFile file, Long userId) throws Exception;
    
    /**
     * 上传帖子图片附件
     * @param file 文件
     * @param userId 用户ID
     * @return 文件访问URL
     * @throws Exception 异常
     */
    String uploadPostPicture(MultipartFile file, Long userId) throws Exception;
    
    /**
     * 上传帖子视频附件
     * @param file 文件
     * @param userId 用户ID
     * @return 文件访问URL
     * @throws Exception 异常
     */
    String uploadPostVideo(MultipartFile file, Long userId) throws Exception;
    
    /**
     * 初始化分片上传
     * @param fileName 文件名
     * @return 初始化结果
     * @throws Exception 异常
     */
    OssFileUploadUtils.InitResult initMultipartUpload(String fileName) throws Exception;
    
    /**
     * 初始化头像分片上传
     * @param fileName 文件名
     * @param userId 用户ID
     * @return 初始化结果
     * @throws Exception 异常
     */
    OssFileUploadUtils.InitResult initAvatarMultipartUpload(String fileName, Long userId) throws Exception;
    
    /**
     * 初始化帖子图片分片上传
     * @param fileName 文件名
     * @param userId 用户ID
     * @return 初始化结果
     * @throws Exception 异常
     */
    OssFileUploadUtils.InitResult initPostPictureMultipartUpload(String fileName, Long userId) throws Exception;
    
    /**
     * 初始化帖子视频分片上传
     * @param fileName 文件名
     * @param userId 用户ID
     * @return 初始化结果
     * @throws Exception 异常
     */
    OssFileUploadUtils.InitResult initPostVideoMultipartUpload(String fileName, Long userId) throws Exception;
    
    /**
     * 上传分片
     * @param uploadId 上传ID
     * @param objectName 对象名称
     * @param partNumber 分片编号
     * @param data 分片数据
     * @throws Exception 异常
     */
    void uploadPart(String uploadId, String objectName, int partNumber, byte[] data) throws Exception;
    
    /**
     * 完成分片上传
     * @param uploadId 上传ID
     * @param objectName 对象名称
     * @param partCount 分片总数
     * @return 文件访问URL
     * @throws Exception 异常
     */
    String completeMultipartUpload(String uploadId, String objectName, int partCount) throws Exception;
    
    /**
     * 加载文件内容
     * @param objectName 对象名称
     * @return 文件输入流
     * @throws Exception 异常
     */
    InputStream loadFile(String objectName) throws Exception;
    
    /**
     * 加载头像文件
     * @param userId 用户ID
     * @param fileName 文件名
     * @return 文件输入流
     * @throws Exception 异常
     */
    InputStream loadAvatar(Long userId, String fileName) throws Exception;
    
    /**
     * 加载帖子图片文件
     * @param userId 用户ID
     * @param fileName 文件名
     * @return 文件输入流
     * @throws Exception 异常
     */
    InputStream loadPostPicture(Long userId, String fileName) throws Exception;
    
    /**
     * 加载帖子视频文件
     * @param userId 用户ID
     * @param fileName 文件名
     * @return 文件输入流
     * @throws Exception 异常
     */
    InputStream loadPostVideo(Long userId, String fileName) throws Exception;
    
    /**
     * 检查文件是否存在
     * @param objectName 对象名称
     * @return 是否存在
     * @throws Exception 异常
     */
    boolean doesFileExist(String objectName) throws Exception;
}