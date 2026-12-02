package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.OrderCreateDto;
import com.wenda.lighting.dto.QuoteDto;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.entity.WorkOrderLog;
import com.wenda.lighting.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "工单")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @Operation(summary = "客户提交报修/预约")
    @SaCheckRole("customer")
    @PostMapping
    public Result<WorkOrder> create(@Valid @RequestBody OrderCreateDto dto) {
        WorkOrder form = new WorkOrder();
        BeanUtils.copyProperties(dto, form);
        return Result.ok(workOrderService.create(StpUtil.getLoginIdAsLong(), form));
    }

    @Operation(summary = "我的工单(客户或师傅)")
    @PostMapping("/mine")
    public Result<List<WorkOrder>> mine() {
        long uid = StpUtil.getLoginIdAsLong();
        String role = StpUtil.getSession().get("role").toString();
        return Result.ok("worker".equals(role)
                ? workOrderService.listByWorker(uid)
                : workOrderService.listByCustomer(uid));
    }

    @Operation(summary = "待接单池(师傅)")
    @SaCheckRole("worker")
    @GetMapping("/pool")
    public Result<List<WorkOrder>> pool() {
        return Result.ok(workOrderService.listPendingPool());
    }

    @Operation(summary = "工单流转日志")
    @GetMapping("/{id}/logs")
    public Result<List<WorkOrderLog>> logs(@PathVariable Long id) {
        return Result.ok(workOrderService.logs(id));
    }

    @Operation(summary = "师傅接单")
    @SaCheckRole("worker")
    @PostMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable Long id) {
        workOrderService.grab(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @Operation(summary = "师傅拒单")
    @SaCheckRole("worker")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestParam(required = false) String reason) {
        workOrderService.reject(id, StpUtil.getLoginIdAsLong(), reason);
        return Result.ok();
    }

    @Operation(summary = "上门签到")
    @SaCheckRole("worker")
    @PostMapping("/{id}/checkin")
    public Result<Void> checkin(@PathVariable Long id) {
        workOrderService.checkin(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @Operation(summary = "完工报价")
    @SaCheckRole("worker")
    @PostMapping("/{id}/quote")
    public Result<Void> quote(@PathVariable Long id, @Valid @RequestBody QuoteDto dto) {
        workOrderService.quote(id, StpUtil.getLoginIdAsLong(),
                dto.getVisitFee(), dto.getLaborFee(), dto.getPartsFee());
        return Result.ok();
    }

    @Operation(summary = "客户验收确认")
    @SaCheckRole("customer")
    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        workOrderService.confirm(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @Operation(summary = "客户驳回返工")
    @SaCheckRole("customer")
    @PostMapping("/{id}/rework")
    public Result<Void> rework(@PathVariable Long id, @RequestParam String reason) {
        workOrderService.rework(id, StpUtil.getLoginIdAsLong(), reason);
        return Result.ok();
    }

    @Operation(summary = "取消工单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam String reason) {
        long uid = StpUtil.getLoginIdAsLong();
        String role = StpUtil.getSession().get("role").toString();
        workOrderService.cancel(id, uid, role, reason);
        return Result.ok();
    }

    @Operation(summary = "收款登记(管理员)")
    @SaCheckRole("admin")
    @PostMapping("/{id}/settle")
    public Result<Void> settle(@PathVariable Long id, @RequestParam(required = false) String remark) {
        workOrderService.settle(id, StpUtil.getLoginIdAsLong(), remark);
        return Result.ok();
    }

    @Operation(summary = "全部工单(管理员)")
    @SaCheckRole("admin")
    @GetMapping
    public Result<List<WorkOrder>> listAll() {
        return Result.ok(workOrderService.listAll());
    }
}
