package com.wenda.lighting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductCategoryDto {
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称不超过50字")
    private String name;
    private Integer sort;
}