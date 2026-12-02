package com.wenda.lighting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("worker_skill")
public class WorkerSkill {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workerId;
    private Long skillId;
}
