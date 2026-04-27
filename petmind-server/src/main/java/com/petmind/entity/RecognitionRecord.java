package com.petmind.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("recognitions")
public class RecognitionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String imageUrl;

    private String breed;

    private String species;

    private BigDecimal confidence;

    private String description;

    private Boolean isLowConfidence;

    private LocalDateTime createTime;
}
