package com.petmind.controller;

import com.petmind.common.Result;
import com.petmind.dto.recognition.SaveRecognitionArchiveDto;
import com.petmind.entity.RecognitionRecord;
import com.petmind.service.OssService;
import com.petmind.service.RecognitionArchiveService;
import com.petmind.service.RecognitionService;
import com.petmind.vo.RecognitionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/recognition")
public class RecognitionController {

    private final RecognitionService recognitionService;
    private final RecognitionArchiveService recognitionArchiveService;
    private final OssService ossService;

    public RecognitionController(
        RecognitionService recognitionService,
        RecognitionArchiveService recognitionArchiveService,
        OssService ossService
    ) {
        this.recognitionService = recognitionService;
        this.recognitionArchiveService = recognitionArchiveService;
        this.ossService = ossService;
    }

    @PostMapping("/identify")
    public Result<RecognitionResult> identify(@RequestParam("image") MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return Result.error("请选择上传图片");
        }

        try {
            RecognitionResult result = recognitionService.recognizePet(image);

            try {
                result.setImageUrl(ossService.uploadFile(image, "recognitions/"));
            } catch (Exception e) {
                log.warn("识别成功，但上传识别图片到 OSS 失败: {}", e.getMessage());
            }

            return Result.success(result);
        } catch (Exception e) {
            log.error("宠物识别失败: {}", e.getMessage(), e);
            String message = e.getMessage();
            if (message == null || message.isBlank()) {
                message = "识图服务异常";
            }
            return Result.error("识别失败: " + message);
        }
    }

    @PostMapping("/archive")
    public Result<RecognitionRecord> archive(@RequestBody SaveRecognitionArchiveDto dto) {
        try {
            return Result.success(recognitionArchiveService.saveArchive(dto));
        } catch (Exception e) {
            log.error("保存识别档案失败: {}", e.getMessage(), e);
            return Result.error("保存识别档案失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public Result<List<RecognitionRecord>> history() {
        try {
            return Result.success(recognitionArchiveService.getCurrentUserHistory());
        } catch (Exception e) {
            log.error("加载识别档案失败: {}", e.getMessage(), e);
            return Result.error("加载识别档案失败: " + e.getMessage());
        }
    }
}
