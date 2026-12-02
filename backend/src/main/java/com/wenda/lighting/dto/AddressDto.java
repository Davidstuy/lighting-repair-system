package com.wenda.lighting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddressDto {
    @NotBlank(message = "联系人不能为空")
    @Size(max = 50, message = "联系人不超过50字")
    private String contactName;
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String contactPhone;
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "地址不超过255字")
    private String detail;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer isDefault;
}