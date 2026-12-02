package com.wenda.lighting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileDto {
    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称不超过50字")
    private String name;
    @Size(max = 255, message = "头像地址过长")
    private String avatar;
}