package com.wenda.lighting.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StockInDto {
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "入库数量至少为1")
    private Integer qty;
    private String remark;
}
