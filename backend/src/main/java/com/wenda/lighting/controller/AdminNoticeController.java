package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.NoticeDto;
import com.wenda.lighting.entity.Notice;
import com.wenda.lighting.service.AdminNoticeService;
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

@Tag(name = "管理端-公告管理")
@RestController
@RequestMapping("/api/admin/notices")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final AdminNoticeService adminNoticeService;

    @Operation(summary = "公告列表(可按状态过滤)")
    @GetMapping
    public Result<List<Notice>> list(@RequestParam(required = false) Integer status) {
        return Result.ok(adminNoticeService.list(status));
    }

    @Operation(summary = "新建公告(草稿)")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody NoticeDto dto) {
        return Result.ok(adminNoticeService.create(dto, StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "编辑公告")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody NoticeDto dto) {
        adminNoticeService.update(id, dto);
        return Result.ok();
    }

    @Operation(summary = "发布/撤回公告")
    @PostMapping("/{id}/status")
    public Result<Void> setStatus(@PathVariable Long id, @RequestParam int status) {
        adminNoticeService.setStatus(id, status);
        return Result.ok();
    }

    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminNoticeService.delete(id);
        return Result.ok();
    }
}