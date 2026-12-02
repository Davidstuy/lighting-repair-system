package com.wenda.lighting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("part")
public class Part {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String spec;
    private String unit;
    private Integer stock;
    private Integer warnThreshold;
    private BigDecimal costPrice;
    private BigDecimal salePrice;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
