package com.wenda.lighting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDto {
    @NotNull(message = "请选择商品分类")
    private Long categoryId;
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称不超过100字")
    private String name;
    @Size(max = 50, message = "型号不超过50字")
    private String model;
    @Size(max = 500, message = "封面地址过长")
    private String coverOssKey;
    private BigDecimal price;
    private Integer status;
}