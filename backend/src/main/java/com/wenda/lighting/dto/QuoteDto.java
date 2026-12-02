package com.wenda.lighting.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class QuoteDto {

    @NotNull @DecimalMin(value = "0", message = "上门费不能为负")
    private BigDecimal visitFee;

    @NotNull @DecimalMin(value = "0", message = "工时费不能为负")
    private BigDecimal laborFee;

    @NotNull @DecimalMin(value = "0", message = "配件费不能为负")
    private BigDecimal partsFee;
}
