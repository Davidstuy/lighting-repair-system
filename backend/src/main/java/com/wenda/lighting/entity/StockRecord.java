package com.wenda.lighting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("stock_record")
public class StockRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long partId;
    private String changeType;
    private Integer qty;
    private Long orderId;
    private Long requestId;
    private Long operatorId;
    private String remark;
    private LocalDateTime createTime;

    public static final String IN = "IN";
    public static final String OUT_REQUEST = "OUT_REQUEST";
    public static final String RETURN = "RETURN";
    public static final String ADJUST = "ADJUST";
}
