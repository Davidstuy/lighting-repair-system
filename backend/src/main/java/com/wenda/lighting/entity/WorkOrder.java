package com.wenda.lighting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("work_order")
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long customerId;
    private Long serviceTypeId;
    private String faultDesc;
    private String addressDetail;
    private BigDecimal lng;
    private BigDecimal lat;
    private LocalDateTime appointmentStart;
    private LocalDateTime appointmentEnd;
    private String status;
    private Long workerId;
    private String dispatchMode;
    private BigDecimal visitFee;
    private BigDecimal laborFee;
    private BigDecimal partsFee;
    private BigDecimal totalFee;
    private LocalDateTime quoteTime;
    private LocalDateTime confirmTime;
    private LocalDateTime settleTime;
    private LocalDateTime checkinTime;
    private LocalDateTime finishTime;
    private Integer reworkCount;
    private String cancelReason;
    @TableLogic
    @TableField(select = false)
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
