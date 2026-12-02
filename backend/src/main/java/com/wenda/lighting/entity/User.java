package com.wenda.lighting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_WORKER = "worker";
    public static final String ROLE_ADMIN = "admin";

    @TableId(type = IdType.AUTO)
    private Long id;
    private String phone;
    private String password;
    private String name;
    private String avatar;
    private String role;
    private Integer status;
    @TableLogic
    @TableField(select = false)
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
