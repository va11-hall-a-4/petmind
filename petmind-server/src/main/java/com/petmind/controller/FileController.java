package com.petmind.controller;

import com.petmind.common.Result;
import com.petmind.service.OssService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/files")
public class FileController {

    private final OssService ossService;

    public FileController(OssService ossService) {
        this.ossService = ossService;
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file, @RequestParam(defaultValue = "misc/") String folder) {
        try {
            String url = ossService.uploadFile(file, folder);
            return Result.success(url);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/upload/multiple")
    public Result<List<String>> uploadMultiple(@RequestParam("files") MultipartFile[] files, @RequestParam(defaultValue = "posts/") String folder) {
        List<String> urls = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                urls.add(ossService.uploadFile(file, folder));
            }
            return Result.success(urls);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
