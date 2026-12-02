package com.wenda.lighting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ServiceTypeDto {
    @NotBlank(message = "名称不能为空")
    @Size(max = 50, message = "名称不超过50字")
    private String name;
    private BigDecimal visitFee;
    private List<Long> skillIds;
}