package com.oddfar.campus.framework.expander;

import com.oddfar.campus.common.utils.SpringUtils;
import com.oddfar.campus.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 阿里云OSS配置信息获取类
 */
@Component
public class AliyunOssConfigExpander {
    
    @Value("${aliyun.oss.endpoint:}")
    private String endpoint;
    
    @Value("${aliyun.oss.access-key-id:}")
    private String accessKeyId;
    
    @Value("${aliyun.oss.access-key-secret:}")
    private String accessKeySecret;
    
    @Value("${aliyun.oss.bucket-name:}")
    private String bucketName;
    
    @Value("${aliyun.oss.role-arn:}")
    private String roleArn;
    
    @Value("${aliyun.oss.dir-prefix:}")
    private String dirPrefix;
    
    public static String getEndpoint() {
        AliyunOssConfigExpander bean = SpringUtils.getBean(AliyunOssConfigExpander.class);
        return StringUtils.isNotBlank(bean.endpoint) ? bean.endpoint : "";
    }
    
    public static String getAccessKeyId() {
        AliyunOssConfigExpander bean = SpringUtils.getBean(AliyunOssConfigExpander.class);
        return StringUtils.isNotBlank(bean.accessKeyId) ? bean.accessKeyId : "";
    }
    
    public static String getAccessKeySecret() {
        AliyunOssConfigExpander bean = SpringUtils.getBean(AliyunOssConfigExpander.class);
        return StringUtils.isNotBlank(bean.accessKeySecret) ? bean.accessKeySecret : "";
    }
    
    public static String getBucketName() {
        AliyunOssConfigExpander bean = SpringUtils.getBean(AliyunOssConfigExpander.class);
        return StringUtils.isNotBlank(bean.bucketName) ? bean.bucketName : "";
    }
    
    public static String getRoleArn() {
        AliyunOssConfigExpander bean = SpringUtils.getBean(AliyunOssConfigExpander.class);
        return StringUtils.isNotBlank(bean.roleArn) ? bean.roleArn : "";
    }
    
    public static String getDirPrefix() {
        AliyunOssConfigExpander bean = SpringUtils.getBean(AliyunOssConfigExpander.class);
        return StringUtils.isNotBlank(bean.dirPrefix) ? bean.dirPrefix : "";
    }
}