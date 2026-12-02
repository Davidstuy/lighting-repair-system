package com.wenda.lighting.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class WorkerProfileDto {
    private String residentAddress;
    private BigDecimal lng;
    private BigDecimal lat;
    private List<Long> skillIds;
}
