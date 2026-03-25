package com.zxj.common.file.service;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.lang.ObjectId;
import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.zxj.common.core.contains.CacheConstants;
import com.zxj.common.core.contains.Constants;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.common.file.config.OSSProperties;
import com.zxj.common.file.domain.OSSResult;
import com.zxj.common.redis.service.RedisService;
import com.zxj.common.security.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

/**
 * OSS service
 */
@Slf4j
@Service
@RefreshScope
public class OSSService {

    @Autowired
    private OSSProperties prop;

    @Autowired
    private OSSClient ossClient;

    @Autowired
    private RedisService redisService;

    @Value("${file.max-time}")
    private int maxTime; // 限制每天上传次数

    @Value("${file.test}")
    private String test; // 是否是测试环境

    /**
     * 上传文件到OSS
     *
     * @param file 文件对象
     * @return OSSResult
     */
    public OSSResult uploadFile(MultipartFile file) throws Exception {
        if (Constants.FALSE.equals(test)) {
            // 不是测试环境, 检查上传次数
            checkUploadCount();
        }
        // 上传文件
        InputStream inputStream = null;
        try {
            String fileName;
            if (file.getOriginalFilename() != null) {
                fileName = file.getOriginalFilename().toLowerCase();
            } else {
                fileName = "a.png";
            }
            String extName = fileName.substring(fileName.lastIndexOf(".") + 1);// 后缀名
            inputStream = file.getInputStream(); // 文件流
            return upload(extName, inputStream); // 上传文件
        } catch (Exception e) {
            log.error("OSS upload file error", e);
            throw new ServiceException(ResultCode.FAILED_FILE_UPLOAD);
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    /**
     * 检查上传次数, 限制每天上传次数 maxTime
     */
    private void checkUploadCount() {
        // 获取当前用户ID
        Long userId = ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        // 获取用户上传次数
        Long times = redisService.getCacheMapValue(CacheConstants.USER_UPLOAD_TIMES_KEY, String.valueOf(userId), Long.class);
        // 如果上传次数大于等于最大上传次数, 则抛出异常
        if (times != null && times >= maxTime) {
            throw new ServiceException(ResultCode.FAILED_FILE_UPLOAD_TIME_LIMIT);
        }
        // 如果上传次数为空或者为0, 则将上传次数加1, 并设置过期时间为当天的最后一秒
        redisService.incrementHashValue(CacheConstants.USER_UPLOAD_TIMES_KEY, String.valueOf(userId), 1);
        if (times == null || times == 0) {
            long seconds = ChronoUnit.SECONDS.between(LocalDateTime.now(),
                    LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0));
            redisService.expire(CacheConstants.USER_UPLOAD_TIMES_KEY, seconds, TimeUnit.SECONDS);
        }
    }

    /**
     * 上传文件
     *
     * @param fileType    文件类型
     * @param inputStream 文件流
     * @return OSSResult
     */
    private OSSResult upload(String fileType, InputStream inputStream) {
        // key pattern: file/id.xxx, cannot start with / - 设置唯一标识, 避免文件名重复数据覆盖
        String key = prop.getPathPrefix() + ObjectId.next() + "." + fileType;

        ObjectMetadata objectMetadata = new ObjectMetadata(); // 文件元数据
        objectMetadata.setObjectAcl(CannedAccessControlList.PublicRead);
        PutObjectRequest request = new PutObjectRequest(prop.getBucketName(), key, inputStream, objectMetadata);
        PutObjectResult putObjectResult;
        try {
            putObjectResult = ossClient.putObject(request);
        } catch (Exception e) {
            log.error("OSS put object error: {}", ExceptionUtil.stacktraceToOneLineString(e, 500));
            throw new ServiceException(ResultCode.FAILED_FILE_UPLOAD);
        }
        return assembleOSSResult(key, putObjectResult);
    }

    /**
     * 组装OSSResult
     *
     * @param key             文件key
     * @param putObjectResult oss上传返回结果
     * @return OSSResult
     */
    private OSSResult assembleOSSResult(String key, PutObjectResult putObjectResult) {
        OSSResult ossResult = new OSSResult();
        if (putObjectResult == null || StrUtil.isBlank(putObjectResult.getRequestId())) {
            // 上传失败
            ossResult.setSuccess(false);
        } else {
            // 上传成功：返回与落库一致的完整 URL（downloadUrl + 对象 key）
            ossResult.setSuccess(true);
            String fullUrl = buildPublicUrl(key);
            ossResult.setName(fullUrl);
            ossResult.setUrl(fullUrl);
        }
        return ossResult;
    }

    /**
     * 拼接对外访问地址：{@link OSSProperties#getDownloadUrl()} + 对象 key，自动处理多余斜杠。
     */
    private String buildPublicUrl(String objectKey) {
        if (StrUtil.isBlank(objectKey)) {
            return StrUtil.emptyToDefault(StrUtil.trim(prop.getDownloadUrl()), "");
        }
        String base = StrUtil.nullToEmpty(prop.getDownloadUrl()).trim();
        String key = objectKey.startsWith("/") ? objectKey.substring(1) : objectKey;
        if (StrUtil.isBlank(base)) {
            return key;
        }
        if (base.endsWith("/")) {
            return base + key;
        }
        return base + "/" + key;
    }
}
