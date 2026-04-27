package com.petmind.dto.community;

import lombok.Data;

@Data
public class CreateCommentDto {
    private String content;
    private Long parentId;
}
