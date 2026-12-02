package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.EvaluationDto;
import com.wenda.lighting.entity.Evaluation;
import com.wenda.lighting.service.EvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "服务评价")
@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @Operation(summary = "客户提交评价")
    @SaCheckRole("customer")
    @PostMapping
    public Result<Evaluation> submit(@Valid @RequestBody EvaluationDto dto) {
        return Result.ok(evaluationService.submit(StpUtil.getLoginIdAsLong(),
                dto.getOrderId(), dto.getScore(), dto.getContent()));
    }

    @Operation(summary = "我的评价(师傅查看)")
    @SaCheckRole("worker")
    @GetMapping("/mine")
    public Result<List<Evaluation>> mine() {
        return Result.ok(evaluationService.listByWorker(StpUtil.getLoginIdAsLong()));
    }
}
