package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.PartRequestDto;
import com.wenda.lighting.entity.PartRequest;
import com.wenda.lighting.service.PartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "配件领用")
@RestController
@RequestMapping("/api/part-requests")
@RequiredArgsConstructor
public class PartRequestController {

    private final PartService partService;

    @Operation(summary = "师傅提交领用申请")
    @SaCheckRole("worker")
    @PostMapping
    public Result<PartRequest> create(@Valid @RequestBody PartRequestDto dto) {
        return Result.ok(partService.createRequest(StpUtil.getLoginIdAsLong(),
                dto.getOrderId(), dto.getPartId(), dto.getQty()));
    }

    @Operation(summary = "我的领用申请(师傅)")
    @SaCheckRole("worker")
    @GetMapping("/mine")
    public Result<List<PartRequest>> mine() {
        return Result.ok(partService.listByWorker(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "领用申请列表(管理端)")
    @SaCheckRole("admin")
    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String status) {
        return Result.ok(partService.listRequestViews(status));
    }

    @Operation(summary = "批准领用(原子扣库存)")
    @SaCheckRole("admin")
    @PostMapping("/{id}/approve")
    public Result<Boolean> approve(@PathVariable Long id) {
        return Result.ok(partService.approve(id, StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "驳回领用")
    @SaCheckRole("admin")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestParam(required = false) String remark) {
        partService.reject(id, StpUtil.getLoginIdAsLong(), remark);
        return Result.ok();
    }
}
