package com.xmy.studentwork.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    /**
     * 上传文件
     * 
     * @param file 文件
     * @return 访问URL
     */
    String upload(MultipartFile file);
}
