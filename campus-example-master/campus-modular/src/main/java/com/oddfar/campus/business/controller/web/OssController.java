package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.framework.api.file.OssFileUploadUtils;
import com.oddfar.campus.framework.service.AliyunOssService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 阿里云OSS相关接口
 */
@RestController
@RequestMapping("/oss")
public class OssController {
    
    @Autowired
    private AliyunOssService aliyunOssService;
    
    /**
     * 普通文件上传
     */
    @PostMapping("/upload")
    public R uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String url = aliyunOssService.uploadFile(file);
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            result.put("fileName", file.getOriginalFilename());
            return R.ok(result);
        } catch (Exception e) {
            return R.error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/upload/avatar")
    public R uploadAvatar(@RequestParam("file") MultipartFile file,
                          @RequestParam("userId") Long userId) {
        try {
            String url = aliyunOssService.uploadAvatar(file, userId);
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            result.put("fileName", file.getOriginalFilename());
            return R.ok(result);
        } catch (Exception e) {
            return R.error("头像上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传帖子图片附件
     */
    @PostMapping("/upload/post/picture")
    public R uploadPostPicture(@RequestParam("file") MultipartFile file,
                               @RequestParam("userId") Long userId) {
        try {
            String url = aliyunOssService.uploadPostPicture(file, userId);
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            result.put("fileName", file.getOriginalFilename());
            return R.ok(result);
        } catch (Exception e) {
            return R.error("帖子图片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传帖子视频附件
     */
    @PostMapping("/upload/post/video")
    public R uploadPostVideo(@RequestParam("file") MultipartFile file,
                             @RequestParam("userId") Long userId) {
        try {
            String url = aliyunOssService.uploadPostVideo(file, userId);
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            result.put("fileName", file.getOriginalFilename());
            return R.ok(result);
        } catch (Exception e) {
            return R.error("帖子视频上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 初始化分片上传
     */
    @PostMapping("/multipart/init")
    public R initMultipartUpload(@RequestBody Map<String, Object> params) {
        try {
            String fileName = (String) params.get("fileName");
            OssFileUploadUtils.InitResult initResult = aliyunOssService.initMultipartUpload(fileName);
            
            Map<String, Object> result = new HashMap<>();
            result.put("uploadId", initResult.getUploadId());
            result.put("objectName", initResult.getObjectName());
            result.put("bucketName", initResult.getBucketName());
            result.put("endpoint", initResult.getEndpoint());
            result.put("host", initResult.getHost());
            result.put("partSize", initResult.getPartSize());
            
            return R.ok(result);
        } catch (Exception e) {
            return R.error("初始化分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 初始化头像分片上传
     */
    @PostMapping("/multipart/init/avatar")
    public R initAvatarMultipartUpload(@RequestBody Map<String, Object> params) {
        try {
            String fileName = (String) params.get("fileName");
            Long userId = Long.valueOf(params.get("userId").toString());
            OssFileUploadUtils.InitResult initResult = aliyunOssService.initAvatarMultipartUpload(fileName, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("uploadId", initResult.getUploadId());
            result.put("objectName", initResult.getObjectName());
            result.put("bucketName", initResult.getBucketName());
            result.put("endpoint", initResult.getEndpoint());
            result.put("host", initResult.getHost());
            result.put("partSize", initResult.getPartSize());
            
            return R.ok(result);
        } catch (Exception e) {
            return R.error("初始化头像分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 初始化帖子图片分片上传
     */
    @PostMapping("/multipart/init/post/picture")
    public R initPostPictureMultipartUpload(@RequestBody Map<String, Object> params) {
        try {
            String fileName = (String) params.get("fileName");
            Long userId = Long.valueOf(params.get("userId").toString());
            OssFileUploadUtils.InitResult initResult = aliyunOssService.initPostPictureMultipartUpload(fileName, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("uploadId", initResult.getUploadId());
            result.put("objectName", initResult.getObjectName());
            result.put("bucketName", initResult.getBucketName());
            result.put("endpoint", initResult.getEndpoint());
            result.put("host", initResult.getHost());
            result.put("partSize", initResult.getPartSize());
            
            return R.ok(result);
        } catch (Exception e) {
            return R.error("初始化帖子图片分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 初始化帖子视频分片上传
     */
    @PostMapping("/multipart/init/post/video")
    public R initPostVideoMultipartUpload(@RequestBody Map<String, Object> params) {
        try {
            String fileName = (String) params.get("fileName");
            Long userId = Long.valueOf(params.get("userId").toString());
            OssFileUploadUtils.InitResult initResult = aliyunOssService.initPostVideoMultipartUpload(fileName, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("uploadId", initResult.getUploadId());
            result.put("objectName", initResult.getObjectName());
            result.put("bucketName", initResult.getBucketName());
            result.put("endpoint", initResult.getEndpoint());
            result.put("host", initResult.getHost());
            result.put("partSize", initResult.getPartSize());
            
            return R.ok(result);
        } catch (Exception e) {
            return R.error("初始化帖子视频分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传分片
     */
    @PostMapping("/multipart/upload")
    public R uploadPart(@RequestParam("uploadId") String uploadId,
                        @RequestParam("objectName") String objectName,
                        @RequestParam("partNumber") Integer partNumber,
                        @RequestParam("file") MultipartFile file) {
        try {
            aliyunOssService.uploadPart(uploadId, objectName, partNumber, file.getBytes());
            return R.ok("分片上传成功");
        } catch (Exception e) {
            return R.error("分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 完成分片上传
     */
    @PostMapping("/multipart/complete")
    public R completeMultipartUpload(@RequestBody Map<String, Object> params) {
        try {
            String uploadId = (String) params.get("uploadId");
            String objectName = (String) params.get("objectName");
            int partCount = (int) params.get("partCount");
            
            String url = aliyunOssService.completeMultipartUpload(uploadId, objectName, partCount);
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("完成分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载文件
     */
    @GetMapping("/load/{objectName:.+}")
    public ResponseEntity<byte[]> loadFile(@PathVariable String objectName, HttpServletResponse response) {
        try (InputStream inputStream = aliyunOssService.loadFile(objectName)) {
            byte[] bytes = readAllBytes(inputStream);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(bytes.length);
            
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
    
    /**
     * 加载头像文件
     */
    @GetMapping("/load/avatar/{userId}/{fileName:.+}")
    public ResponseEntity<byte[]> loadAvatar(@PathVariable Long userId, @PathVariable String fileName) {
        try (InputStream inputStream = aliyunOssService.loadAvatar(userId, fileName)) {
            byte[] bytes = readAllBytes(inputStream);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentLength(bytes.length);
            
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
    
    /**
     * 加载帖子图片文件
     */
    @GetMapping("/load/post/picture/{userId}/{fileName:.+}")
    public ResponseEntity<byte[]> loadPostPicture(@PathVariable Long userId, @PathVariable String fileName) {
        try (InputStream inputStream = aliyunOssService.loadPostPicture(userId, fileName)) {
            byte[] bytes = readAllBytes(inputStream);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG);
            headers.setContentLength(bytes.length);
            
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
    
    /**
     * 加载帖子视频文件
     */
    @GetMapping("/load/post/video/{userId}/{fileName:.+}")
    public ResponseEntity<byte[]> loadPostVideo(@PathVariable Long userId, @PathVariable String fileName) {
        try (InputStream inputStream = aliyunOssService.loadPostVideo(userId, fileName)) {
            byte[] bytes = readAllBytes(inputStream);
            
            HttpHeaders headers = new HttpHeaders();
            // 视频文件类型
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(bytes.length);
            
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
    
    /**
     * 检查文件是否存在
     */
    @GetMapping("/exists/{objectName:.+}")
    public R doesFileExist(@PathVariable String objectName) {
        try {
            boolean exists = aliyunOssService.doesFileExist(objectName);
            Map<String, Object> result = new HashMap<>();
            result.put("exists", exists);
            return R.ok(result);
        } catch (Exception e) {
            return R.error("检查文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 从输入流中读取所有字节
     * @param inputStream 输入流
     * @return 字节数组
     * @throws Exception 异常
     */
    private byte[] readAllBytes(InputStream inputStream) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024];
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }
}