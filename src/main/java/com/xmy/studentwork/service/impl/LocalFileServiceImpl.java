package com.xmy.studentwork.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.xmy.studentwork.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Service
@Slf4j
public class LocalFileServiceImpl implements FileService {

    // 默认存到项目跟目录下的 upload 文件夹
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/upload/";

    @Value("${server.port:8080}")
    private String port;

    @Override
    public String upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 1. 生成文件名
        String originalFilename = file.getOriginalFilename();
        String suffix = StrUtil.subAfter(originalFilename, ".", true);
        String fileName = UUID.fastUUID().toString(true) + "." + suffix;

        // 2. 确保目录存在
        if (!FileUtil.exist(UPLOAD_DIR)) {
            FileUtil.mkdir(UPLOAD_DIR);
        }

        // 3. 落盘
        try {
            file.transferTo(new File(UPLOAD_DIR + fileName));
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败");
        }

        // 4. 返回 URL (http://localhost:8080/files/xxx.jpg)
        // 注意: 生产环境这里应该是域名，开发环境暂用 localhost
        return "http://localhost:" + port + "/files/" + fileName;
    }
}
