package com.petmind.dto.auth;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileDto {

    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称不能超过50个字符")
    private String nickname;

    @Size(max = 500, message = "头像链接过长")
    private String avatarUrl;

    @Size(max = 200, message = "简介不能超过200个字符")
    private String bio;

    @Size(max = 100, message = "所在地不能超过100个字符")
    private String location;

    @Max(value = 99, message = "养宠年限不能超过99年")
    private Integer petYears;
}
