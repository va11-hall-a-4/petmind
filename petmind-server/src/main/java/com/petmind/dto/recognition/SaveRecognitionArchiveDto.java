package com.petmind.dto.recognition;

import lombok.Data;

@Data
public class SaveRecognitionArchiveDto {

    private String imageUrl;

    private String breed;

    private String species;

    private Integer confidence;

    private String description;

    private Boolean isLowConfidence;
}
