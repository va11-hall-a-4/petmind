package com.petmind.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmind.dto.recognition.SaveRecognitionArchiveDto;
import com.petmind.entity.RecognitionRecord;
import com.petmind.entity.User;
import com.petmind.mapper.RecognitionRecordMapper;
import com.petmind.mapper.UserMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecognitionArchiveService {

    private static final int LOW_CONFIDENCE_THRESHOLD = 70;

    private final RecognitionRecordMapper recognitionRecordMapper;
    private final UserMapper userMapper;
    private final OssService ossService;

    public RecognitionArchiveService(
        RecognitionRecordMapper recognitionRecordMapper,
        UserMapper userMapper,
        OssService ossService
    ) {
        this.recognitionRecordMapper = recognitionRecordMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
    }

    public RecognitionRecord saveArchive(SaveRecognitionArchiveDto dto) {
        User user = getCurrentUserEntity();

        if (dto == null) {
            throw new RuntimeException("识别档案不能为空");
        }
        if (dto.getImageUrl() == null || dto.getImageUrl().isBlank()) {
            throw new RuntimeException("识别图片不能为空");
        }
        if (dto.getBreed() == null || dto.getBreed().isBlank()) {
            throw new RuntimeException("识别品种不能为空");
        }

        RecognitionRecord record = new RecognitionRecord();
        record.setUserId(user.getId());
        record.setImageUrl(ossService.normalizeStoredUrl(dto.getImageUrl()));
        record.setBreed(dto.getBreed().trim());
        record.setSpecies(dto.getSpecies() == null || dto.getSpecies().isBlank() ? "other" : dto.getSpecies().trim());
        record.setConfidence(normalizeConfidence(dto.getConfidence()));
        record.setDescription(dto.getDescription() == null ? "" : dto.getDescription().trim());
        record.setIsLowConfidence(resolveLowConfidence(dto.getConfidence(), dto.getIsLowConfidence()));
        record.setCreateTime(LocalDateTime.now());

        recognitionRecordMapper.insert(record);
        return decorateRecord(recognitionRecordMapper.selectById(record.getId()));
    }

    public List<RecognitionRecord> getCurrentUserHistory() {
        User user = getCurrentUserEntity();
        List<RecognitionRecord> records = recognitionRecordMapper.selectList(
            new LambdaQueryWrapper<RecognitionRecord>()
                .eq(RecognitionRecord::getUserId, user.getId())
                .orderByDesc(RecognitionRecord::getCreateTime)
        );
        records.forEach(this::decorateRecord);
        return records;
    }

    private BigDecimal normalizeConfidence(Integer confidence) {
        int value = confidence == null ? 0 : confidence;
        if (value < 0) {
            value = 0;
        }
        if (value > 100) {
            value = 100;
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private Boolean resolveLowConfidence(Integer confidence, Boolean isLowConfidence) {
        if (isLowConfidence != null) {
            return isLowConfidence;
        }
        return confidence == null || confidence < LOW_CONFIDENCE_THRESHOLD;
    }

    private RecognitionRecord decorateRecord(RecognitionRecord record) {
        if (record == null) {
            return null;
        }
        record.setImageUrl(ossService.resolveAccessibleUrl(record.getImageUrl()));
        return record;
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未登录");
        }

        String username = authentication.getName();
        if (username == null || username.isBlank() || "anonymousUser".equals(username)) {
            throw new RuntimeException("用户未登录");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, username).or().eq(User::getEmail, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        return user;
    }
}
