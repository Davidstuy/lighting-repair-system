package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.service.AdminCustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "管理端-客户管理")
@RestController
@RequestMapping("/api/admin/customers")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class AdminCustomerController {

    private final AdminCustomerService adminCustomerService;

    @Operation(summary = "客户列表(含工单/消费统计)")
    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(adminCustomerService.list(keyword));
    }

    @Operation(summary = "客户详情(含历史工单)")
    @GetMapping("/{userId}")
    public Result<Map<String, Object>> detail(@PathVariable Long userId) {
        return Result.ok(adminCustomerService.detail(userId));
    }

    @Operation(summary = "禁用/启用账号")
    @PostMapping("/{userId}/status")
    public Result<Void> setStatus(@PathVariable Long userId, @RequestParam int status) {
        adminCustomerService.setStatus(userId, status);
        return Result.ok();
    }
}