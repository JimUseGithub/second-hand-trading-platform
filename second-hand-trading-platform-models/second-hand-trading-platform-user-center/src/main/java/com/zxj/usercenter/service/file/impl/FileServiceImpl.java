package com.zxj.usercenter.service.file.impl;


import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.file.domain.OSSResult;
import com.zxj.common.file.service.OSSService;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.usercenter.service.file.IFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class FileServiceImpl implements IFileService {

    @Autowired
    private OSSService ossService;

    @Override
    public OSSResult upload(MultipartFile file) {
        try {
            return ossService.uploadFile(file);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new ServiceException(ResultCode.FAILED_FILE_UPLOAD);
        }
    }
}
