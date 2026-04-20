package com.barbershop.common.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Component
public class OssUtil {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    @Value("${aliyun.oss.public-domain}")
    private String publicDomain;

    /**
     * 上传图片文件到 OSS，返回访问 URL
     */
    public String uploadImage(MultipartFile file) throws IOException {
        // 创建 OSS 客户端
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 生成唯一文件名：前缀_时间戳_原文件名后缀
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String objectName = "images/" + UUID.randomUUID().toString().replace("-", "") + suffix;

        // 上传
        InputStream inputStream = file.getInputStream();
        ossClient.putObject(bucketName, objectName, inputStream);

        // 关闭客户端
        ossClient.shutdown();

        // 返回公网访问地址
        return publicDomain + "/" + objectName;
    }

    /**
     * 删除 OSS 上的文件
     */
    public void deleteFile(String objectName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        // 从完整 URL 中提取 objectName
        String key = objectName.replace(publicDomain + "/", "");
        ossClient.deleteObject(bucketName, key);
        ossClient.shutdown();
    }
}
