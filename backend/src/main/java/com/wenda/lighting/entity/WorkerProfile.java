package com.wenda.lighting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("worker_profile")
public class WorkerProfile {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String residentAddress;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer onDuty;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Integer totalOrders;
    private Integer avgResponseMinutes;
}
