package com.oddfar.campus.framework.api.file;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.*;
import com.oddfar.campus.framework.expander.AliyunOssConfigExpander;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 阿里云OSS文件上传工具类
 */
public class OssFileUploadUtils {

    // 分片大小 5MB
    private static final long PART_SIZE = 5 * 1024 * 1024L;

    /**
     * 上传文件到OSS
     * @param file 文件
     * @return 文件访问URL
     * @throws Exception 异常
     */
    public static String upload(MultipartFile file) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();
        String dirPrefix = AliyunOssConfigExpander.getDirPrefix();

        // 创建OSSClient实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String datePath = DateUtil.format(new Date(), "yyyy/MM/dd");
            String objectName = dirPrefix + datePath + "/" + IdUtil.fastSimpleUUID() + fileExtension;

            // 上传文件
            ossClient.putObject(bucketName, objectName, file.getInputStream());

            // 返回文件访问URL
            return getObjectUrl(endpoint, bucketName, objectName);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 上传文件到OSS（按用户和功能模块分类）
     * @param file 文件
     * @param userId 用户ID
     * @param module 模块名称 (avatar/post)
     * @param fileType 文件类型 (picture/video)
     * @return 文件访问URL
     * @throws Exception 异常
     */
    public static String upload(MultipartFile file, Long userId, String module, String fileType) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();

        // 创建OSSClient实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 构建对象存储路径
            String objectName = buildObjectName(userId, module, fileType, fileExtension);

            // 上传文件
            ossClient.putObject(bucketName, objectName, file.getInputStream());

            // 返回文件访问URL
            return getObjectUrl(endpoint, bucketName, objectName);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 上传头像文件
     * @param file 文件
     * @param userId 用户ID
     * @return 文件访问URL
     * @throws Exception 异常
     */
    public static String uploadAvatar(MultipartFile file, Long userId) throws Exception {
        return upload(file, userId, "avatar", null);
    }

    /**
     * 上传帖子图片附件
     * @param file 文件
     * @param userId 用户ID
     * @return 文件访问URL
     * @throws Exception 异常
     */
    public static String uploadPostPicture(MultipartFile file, Long userId) throws Exception {
        return upload(file, userId, "post", "picture");
    }

    /**
     * 上传帖子视频附件
     * @param file 文件
     * @param userId 用户ID
     * @return 文件访问URL
     * @throws Exception 异常
     */
    public static String uploadPostVideo(MultipartFile file, Long userId) throws Exception {
        return upload(file, userId, "post", "video");
    }

    /**
     * 初始化分片上传
     * @param fileName 文件名
     * @return 初始化结果
     * @throws Exception 异常
     */
    public static InitResult initMultipartUpload(String fileName) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();
        String dirPrefix = AliyunOssConfigExpander.getDirPrefix();

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            String datePath = DateUtil.format(new Date(), "yyyy/MM/dd");
            String objectName = dirPrefix + datePath + "/" + IdUtil.fastSimpleUUID() +
                (fileName.contains(".") ? fileName.substring(fileName.lastIndexOf(".")) : "");

            // 初始化分片上传
            InitiateMultipartUploadRequest request = new InitiateMultipartUploadRequest(bucketName, objectName);
            InitiateMultipartUploadResult result = ossClient.initiateMultipartUpload(request);

            String uploadId = result.getUploadId();

            InitResult initResult = new InitResult();
            initResult.setUploadId(uploadId);
            initResult.setObjectName(objectName);
            initResult.setBucketName(bucketName);
            initResult.setEndpoint(endpoint);
            initResult.setHost("https://" + bucketName + "." + endpoint);
            initResult.setPartSize(PART_SIZE);

            return initResult;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 初始化分片上传（按用户和功能模块分类）
     * @param fileName 文件名
     * @param userId 用户ID
     * @param module 模块名称 (avatar/post)
     * @param fileType 文件类型 (picture/video)
     * @return 初始化结果
     * @throws Exception 异常
     */
    public static InitResult initMultipartUpload(String fileName, Long userId, String module, String fileType) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 构建对象存储路径
            String fileExtension = "";
            if (fileName != null && fileName.contains(".")) {
                fileExtension = fileName.substring(fileName.lastIndexOf("."));
            }

            String objectName = buildObjectName(userId, module, fileType, fileExtension);

            // 初始化分片上传
            InitiateMultipartUploadRequest request = new InitiateMultipartUploadRequest(bucketName, objectName);
            InitiateMultipartUploadResult result = ossClient.initiateMultipartUpload(request);

            String uploadId = result.getUploadId();

            InitResult initResult = new InitResult();
            initResult.setUploadId(uploadId);
            initResult.setObjectName(objectName);
            initResult.setBucketName(bucketName);
            initResult.setEndpoint(endpoint);
            initResult.setHost("https://" + bucketName + "." + endpoint);
            initResult.setPartSize(PART_SIZE);

            return initResult;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 初始化头像分片上传
     * @param fileName 文件名
     * @param userId 用户ID
     * @return 初始化结果
     * @throws Exception 异常
     */
    public static InitResult initAvatarMultipartUpload(String fileName, Long userId) throws Exception {
        return initMultipartUpload(fileName, userId, "avatar", null);
    }

    /**
     * 初始化帖子图片分片上传
     * @param fileName 文件名
     * @param userId 用户ID
     * @return 初始化结果
     * @throws Exception 异常
     */
    public static InitResult initPostPictureMultipartUpload(String fileName, Long userId) throws Exception {
        return initMultipartUpload(fileName, userId, "post", "picture");
    }

    /**
     * 初始化帖子视频分片上传
     * @param fileName 文件名
     * @param userId 用户ID
     * @return 初始化结果
     * @throws Exception 异常
     */
    public static InitResult initPostVideoMultipartUpload(String fileName, Long userId) throws Exception {
        return initMultipartUpload(fileName, userId, "post", "video");
    }

    /**
     * 上传分片
     * @param uploadId 上传ID
     * @param objectName 对象名称
     * @param partNumber 分片编号
     * @param data 分片数据
     * @throws Exception 异常
     */
    public static void uploadPart(String uploadId, String objectName, int partNumber, byte[] data) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 创建上传分片请求
            UploadPartRequest uploadPartRequest = new UploadPartRequest();
            uploadPartRequest.setBucketName(bucketName);
            uploadPartRequest.setKey(objectName);
            uploadPartRequest.setUploadId(uploadId);
            uploadPartRequest.setInputStream(new ByteArrayInputStream(data));
            uploadPartRequest.setPartSize(data.length);
            uploadPartRequest.setPartNumber(partNumber);

            // 上传分片
            ossClient.uploadPart(uploadPartRequest);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 完成分片上传
     * @param uploadId 上传ID
     * @param objectName 对象名称
     * @param partCount 分片总数
     * @return 文件访问URL
     * @throws Exception 异常
     */
    public static String completeMultipartUpload(String uploadId, String objectName, int partCount) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 获取所有分片
            ListPartsRequest listPartsRequest = new ListPartsRequest(bucketName, objectName, uploadId);
            PartListing partListing = ossClient.listParts(listPartsRequest);

            // 将PartSummary列表转换为PartETag列表
            List<PartETag> partETags = new ArrayList<>();
            for (PartSummary part : partListing.getParts()) {
                PartETag partETag = new PartETag(part.getPartNumber(), part.getETag());
                partETags.add(partETag);
            }

            // 完成分片上传
            CompleteMultipartUploadRequest completeMultipartUploadRequest =
                new CompleteMultipartUploadRequest(bucketName, objectName, uploadId, partETags);
            CompleteMultipartUploadResult completeMultipartUploadResult =
                ossClient.completeMultipartUpload(completeMultipartUploadRequest);

            // 返回文件访问URL
            return getObjectUrl(endpoint, bucketName, objectName);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 加载文件内容
     * @param objectName 对象名称
     * @return 文件输入流
     * @throws Exception 异常
     */
    public static InputStream loadFile(String objectName) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();

        // 创建OSSClient实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 下载文件到流
            OSSObject ossObject = ossClient.getObject(bucketName, objectName);
            return ossObject.getObjectContent();
        } catch (Exception e) {
            if (ossClient != null) {
                ossClient.shutdown();
            }
            throw e;
        }
    }

    /**
     * 加载头像文件
     * @param userId 用户ID
     * @param fileName 文件名
     * @return 文件输入流
     * @throws Exception 异常
     */
    public static InputStream loadAvatar(Long userId, String fileName) throws Exception {
        String objectName = buildObjectName(userId, "avatar", null, getFileExtension(fileName));
        return loadFile(objectName);
    }

    /**
     * 加载帖子图片文件
     * @param userId 用户ID
     * @param fileName 文件名
     * @return 文件输入流
     * @throws Exception 异常
     */
    public static InputStream loadPostPicture(Long userId, String fileName) throws Exception {
        String objectName = buildObjectName(userId, "post", "picture", getFileExtension(fileName));
        return loadFile(objectName);
    }

    /**
     * 加载帖子视频文件
     * @param userId 用户ID
     * @param fileName 文件名
     * @return 文件输入流
     * @throws Exception 异常
     */
    public static InputStream loadPostVideo(Long userId, String fileName) throws Exception {
        String objectName = buildObjectName(userId, "post", "video", getFileExtension(fileName));
        return loadFile(objectName);
    }

    /**
     * 检查文件是否存在
     * @param objectName 对象名称
     * @return 是否存在
     * @throws Exception 异常
     */
    public static boolean doesFileExist(String objectName) throws Exception {
        String endpoint = AliyunOssConfigExpander.getEndpoint();
        String accessKeyId = AliyunOssConfigExpander.getAccessKeyId();
        String accessKeySecret = AliyunOssConfigExpander.getAccessKeySecret();
        String bucketName = AliyunOssConfigExpander.getBucketName();

        // 创建OSSClient实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            return ossClient.doesObjectExist(bucketName, objectName);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 文件扩展名
     */
    private static String getFileExtension(String fileName) {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return "";
    }

    /**
     * 构建对象存储路径
     * @param userId 用户ID
     * @param module 模块名称
     * @param fileType 文件类型
     * @param fileExtension 文件扩展名
     * @return 对象名称
     */
    private static String buildObjectName(Long userId, String module, String fileType, String fileExtension) {
        // 根目录
        StringBuilder objectName = new StringBuilder("campus/");

        // 用户目录
        if (userId != null) {
            objectName.append("user_").append(userId).append("/");
        } else {
            // 如果没有用户ID，使用默认目录
            objectName.append("default/");
        }

        // 模块目录
        if ("avatar".equals(module)) {
            objectName.append("avatar/");
        } else if ("post".equals(module)) {
            objectName.append("post/");
            // 文件类型目录
            if ("picture".equals(fileType)) {
                objectName.append("picture/");
            } else if ("video".equals(fileType)) {
                objectName.append("video/");
            }
        }

        // 添加日期路径和唯一文件名
        String datePath = DateUtil.format(new Date(), "yyyy/MM/dd");
        objectName.append(datePath).append("/").append(IdUtil.fastSimpleUUID()).append(fileExtension);

        return objectName.toString();
    }

    /**
     * 获取文件访问URL
     * @param endpoint OSS endpoint
     * @param bucketName bucket名称
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    private static String getObjectUrl(String endpoint, String bucketName, String objectName) {
        return "https://" + bucketName + "." + endpoint + "/" + objectName;
    }

    /**
     * 初始化结果类
     */
    @Setter
    @Getter
    public static class InitResult {
        private String uploadId;
        private String objectName;
        private String bucketName;
        private String endpoint;
        private String host;
        private long partSize;

    }
}