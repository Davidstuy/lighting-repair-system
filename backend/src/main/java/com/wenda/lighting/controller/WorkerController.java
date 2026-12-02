package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.service.WorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "师傅端-个人中心")
@RestController
@RequestMapping("/api/worker")
@SaCheckRole("worker")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    @Operation(summary = "我的档案(含技能/绩效)")
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        return Result.ok(workerService.profile(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "切换本人在岗状态")
    @PostMapping("/on-duty")
    public Result<Void> setOnDuty(@RequestParam int onDuty) {
        workerService.setOnDuty(StpUtil.getLoginIdAsLong(), onDuty);
        return Result.ok();
    }

    @Operation(summary = "我的绩效(工单统计/收入/评价)")
    @GetMapping("/performance")
    public Result<Map<String, Object>> performance() {
        return Result.ok(workerService.performance(StpUtil.getLoginIdAsLong()));
    }
}