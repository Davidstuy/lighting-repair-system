package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.AdjustDto;
import com.wenda.lighting.dto.StockInDto;
import com.wenda.lighting.entity.Part;
import com.wenda.lighting.entity.StockRecord;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "配件库存")
@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {

    private final PartService partService;

    @Operation(summary = "配件列表")
    @GetMapping
    public Result<List<Part>> list() {
        return Result.ok(partService.listParts());
    }

    @Operation(summary = "低库存告警列表")
    @SaCheckRole("admin")
    @GetMapping("/low-stock")
    public Result<List<Part>> lowStock() {
        return Result.ok(partService.lowStock());
    }

    @Operation(summary = "配件入库")
    @SaCheckRole("admin")
    @PostMapping("/{id}/stock-in")
    public Result<Void> stockIn(@PathVariable Long id, @Valid @RequestBody StockInDto dto) {
        partService.stockIn(id, dto.getQty(), StpUtil.getLoginIdAsLong(), dto.getRemark());
        return Result.ok();
    }

    @Operation(summary = "出入库流水")
    @SaCheckRole("admin")
    @GetMapping("/{id}/records")
    public Result<List<StockRecord>> records(@PathVariable Long id) {
        return Result.ok(partService.stockRecords(id));
    }

    @Operation(summary = "盘点调整库存")
    @SaCheckRole("admin")
    @PostMapping("/{id}/adjust")
    public Result<Void> adjust(@PathVariable Long id, @Valid @RequestBody AdjustDto dto) {
        partService.adjust(id, dto.getStock(), StpUtil.getLoginIdAsLong(), dto.getRemark());
        return Result.ok();
    }
}
