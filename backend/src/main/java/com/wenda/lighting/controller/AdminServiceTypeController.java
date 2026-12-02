package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.ServiceTypeDto;
import com.wenda.lighting.service.AdminServiceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "管理端-服务类型管理")
@RestController
@RequestMapping("/api/admin/service-types")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class AdminServiceTypeController {

    private final AdminServiceTypeService adminServiceTypeService;

    @Operation(summary = "服务类型列表(含所需技能)")
    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(adminServiceTypeService.list());
    }

    @Operation(summary = "新增服务类型")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ServiceTypeDto dto) {
        return Result.ok(adminServiceTypeService.create(dto));
    }

    @Operation(summary = "编辑服务类型/所需技能")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ServiceTypeDto dto) {
        adminServiceTypeService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "上架/下架服务类型")
    @PostMapping("/{id}/status")
    public Result<Void> setStatus(@PathVariable Long id, @RequestParam int status) {
        adminServiceTypeService.setStatus(id, status);
        return Result.ok();
    }

    @Operation(summary = "删除服务类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminServiceTypeService.delete(id);
        return Result.ok();
    }
}