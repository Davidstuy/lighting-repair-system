package com.wenda.lighting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderCreateDto {

    @NotNull(message = "服务类型不能为空")
    private Long serviceTypeId;

    private String faultDesc;

    @NotBlank(message = "服务地址不能为空")
    private String addressDetail;

    private BigDecimal lng;
    private BigDecimal lat;

    @NotNull(message = "预约开始时间不能为空")
    private LocalDateTime appointmentStart;

    @NotNull(message = "预约结束时间不能为空")
    private LocalDateTime appointmentEnd;
}
