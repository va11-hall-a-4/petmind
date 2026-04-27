package com.petmind.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RecognitionResult {
    private String breed;           // 品种名称
    private String species;         // 种类：cat/dog/other
    private Integer confidence;       // 置信度 0-100
    private String description;     // 品种描述
    private String imageUrl;        // 图片URL（如生成）
    private Boolean isLowConfidence; // 是否低置信度

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
