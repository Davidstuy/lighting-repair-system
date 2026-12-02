package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.entity.WorkerProfile;
import com.wenda.lighting.mapper.UserMapper;
import com.wenda.lighting.mapper.WorkerProfileMapper;
import com.wenda.lighting.service.DispatchService;
import com.wenda.lighting.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "派单")
@RestController
@RequestMapping("/api/dispatch")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class DispatchController {

    private final DispatchService dispatchService;
    private final WorkOrderService workOrderService;
    private final WorkerProfileMapper workerProfileMapper;
    private final UserMapper userMapper;

    @Operation(summary = "Top3 推荐候选")
    @GetMapping("/recommend/{orderId}")
    public Result<List<DispatchService.Recommendation>> recommend(@PathVariable Long orderId) {
        return Result.ok(dispatchService.recommend(orderId));
    }

    @Operation(summary = "指派师傅")
    @PostMapping("/assign")
    public Result<Void> assign(@RequestParam Long orderId, @RequestParam Long workerId) {
        workOrderService.assign(orderId, workerId, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @Operation(summary = "师傅列表(含档案)")
    @GetMapping("/workers")
    public Result<List<Map<String, Object>>> workers() {
        List<WorkerProfile> profiles = workerProfileMapper.selectList(
                new LambdaQueryWrapper<WorkerProfile>().orderByAsc(WorkerProfile::getUserId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (WorkerProfile p : profiles) {
            User u = userMapper.selectById(p.getUserId());
            if (u == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("userId", u.getId());
            item.put("name", u.getName());
            item.put("phone", u.getPhone());
            item.put("onDuty", p.getOnDuty());
            item.put("ratingAvg", p.getRatingAvg());
            item.put("residentAddress", p.getResidentAddress());
            result.add(item);
        }
        return Result.ok(result);
    }
}
