package com.wenda.lighting.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PartRequestDto {
    @NotNull(message = "工单不能为空")
    private Long orderId;
    @NotNull(message = "配件不能为空")
    private Long partId;
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "领用数量至少为1")
    private Integer qty;
}
