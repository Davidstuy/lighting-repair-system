package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.WorkerCreateDto;
import com.wenda.lighting.dto.WorkerProfileDto;
import com.wenda.lighting.entity.Skill;
import com.wenda.lighting.service.AdminWorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

@Tag(name = "管理端-师傅管理")
@RestController
@RequestMapping("/api/admin/workers")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class AdminWorkerController {

    private final AdminWorkerService adminWorkerService;

    @Operation(summary = "师傅列表(含档案/技能/绩效)")
    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(adminWorkerService.list());
    }

    @Operation(summary = "技能字典")
    @GetMapping("/skills")
    public Result<List<Skill>> skills() {
        return Result.ok(adminWorkerService.skills());
    }

    @Operation(summary = "新增师傅")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody WorkerCreateDto dto) {
        return Result.ok(adminWorkerService.create(dto));
    }

    @Operation(summary = "编辑师傅档案/技能")
    @PutMapping("/{userId}/profile")
    public Result<Void> updateProfile(@PathVariable Long userId, @RequestBody WorkerProfileDto dto) {
        adminWorkerService.updateProfile(userId, dto);
        return Result.ok();
    }

    @Operation(summary = "设置在岗状态")
    @PostMapping("/{userId}/on-duty")
    public Result<Void> setOnDuty(@PathVariable Long userId, @RequestParam int onDuty) {
        adminWorkerService.setOnDuty(userId, onDuty);
        return Result.ok();
    }

    @Operation(summary = "禁用/启用账号")
    @PostMapping("/{userId}/status")
    public Result<Void> setStatus(@PathVariable Long userId, @RequestParam int status) {
        adminWorkerService.setStatus(userId, status);
        return Result.ok();
    }
}
