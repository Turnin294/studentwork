package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "通用接口")
@RestController
@RequestMapping("/common")
@RequiredArgsConstructor
public class CommonController {

    private final FileService fileService;

    @Operation(summary = "文件上传")
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public Result<String> upload(@RequestPart("file") MultipartFile file) {
        return Result.success(fileService.upload(file));
    }
}
