package com.wenda.lighting.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.entity.ServiceType;
import com.wenda.lighting.mapper.ServiceTypeMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final ServiceTypeMapper serviceTypeMapper;

    public CatalogController(ServiceTypeMapper serviceTypeMapper) {
        this.serviceTypeMapper = serviceTypeMapper;
    }

    @GetMapping("/service-types")
    public Result<List<ServiceType>> serviceTypes() {
        return Result.ok(serviceTypeMapper.selectList(
                new LambdaQueryWrapper<ServiceType>().eq(ServiceType::getStatus, 1)));
    }
}
