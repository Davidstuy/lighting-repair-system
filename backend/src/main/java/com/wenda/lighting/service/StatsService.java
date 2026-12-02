package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wenda.lighting.entity.ServiceType;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.entity.WorkOrderLog;
import com.wenda.lighting.entity.WorkerProfile;
import com.wenda.lighting.mapper.ServiceTypeMapper;
import com.wenda.lighting.mapper.UserMapper;
import com.wenda.lighting.mapper.WorkOrderLogMapper;
import com.wenda.lighting.mapper.WorkOrderMapper;
import com.wenda.lighting.mapper.WorkerProfileMapper;
import com.wenda.lighting.statemachine.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MM-dd");

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper workOrderLogMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final UserMapper userMapper;
    private final ServiceTypeMapper serviceTypeMapper;

    public Map<String, Object> dashboard() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        Map<String, Object> cards = new HashMap<>();
        cards.put("todayOrders", workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .ge(WorkOrder::getCreateTime, todayStart)));
        cards.put("activeOrders", workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .notIn(WorkOrder::getStatus,
                        OrderStatus.COMPLETED.name(), OrderStatus.EVALUATED.name(), OrderStatus.CANCELLED.name())));
        cards.put("timeoutAlerts", workOrderLogMapper.selectCount(new LambdaQueryWrapper<WorkOrderLog>()
                .eq(WorkOrderLog::getOperatorType, "system")));
        cards.put("monthRevenue", monthRevenue(monthStart));

        Map<String, Object> result = new HashMap<>();
        result.put("cards", cards);
        result.put("statusDist", statusDist());
        result.put("trend", trend());
        result.put("typeDist", typeDist());
        result.put("workerRank", workerRank());
        return result;
    }

    private BigDecimal monthRevenue(LocalDateTime monthStart) {
        QueryWrapper<WorkOrder> w = new QueryWrapper<>();
        w.select("IFNULL(SUM(total_fee),0) AS rev")
                .in("status", OrderStatus.COMPLETED.name(), OrderStatus.EVALUATED.name())
                .ge("settle_time", monthStart);
        List<Map<String, Object>> rows = workOrderMapper.selectMaps(w);
        Object rev = rows.isEmpty() ? 0 : rows.get(0).get("rev");
        return rev == null ? BigDecimal.ZERO : new BigDecimal(rev.toString());
    }

    private List<Map<String, Object>> statusDist() {
        QueryWrapper<WorkOrder> w = new QueryWrapper<>();
        w.select("status", "COUNT(*) AS cnt").groupBy("status");
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : workOrderMapper.selectMaps(w)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", row.get("status"));
            item.put("value", ((Number) row.get("cnt")).longValue());
            out.add(item);
        }
        return out;
    }

    private List<Map<String, Object>> trend() {
        LocalDate start = LocalDate.now().minusDays(6);
        QueryWrapper<WorkOrder> w = new QueryWrapper<>();
        w.select("DATE(create_time) AS d", "COUNT(*) AS cnt")
                .ge("create_time", start.atStartOfDay())
                .groupBy("DATE(create_time)");
        Map<String, Long> byDay = new HashMap<>();
        for (Map<String, Object> row : workOrderMapper.selectMaps(w)) {
            byDay.put(String.valueOf(row.get("d")), ((Number) row.get("cnt")).longValue());
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", day.format(DAY));
            item.put("count", byDay.getOrDefault(day.toString(), 0L));
            out.add(item);
        }
        return out;
    }

    private List<Map<String, Object>> typeDist() {
        Map<Long, String> names = new HashMap<>();
        for (ServiceType t : serviceTypeMapper.selectList(null)) {
            names.put(t.getId(), t.getName());
        }
        QueryWrapper<WorkOrder> w = new QueryWrapper<>();
        w.select("service_type_id AS tid", "COUNT(*) AS cnt").groupBy("service_type_id");
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : workOrderMapper.selectMaps(w)) {
            Long tid = ((Number) row.get("tid")).longValue();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", names.getOrDefault(tid, "类型#" + tid));
            item.put("value", ((Number) row.get("cnt")).longValue());
            out.add(item);
        }
        return out;
    }

    private List<Map<String, Object>> workerRank() {
        List<WorkerProfile> profiles = workerProfileMapper.selectList(new LambdaQueryWrapper<WorkerProfile>()
                .orderByDesc(WorkerProfile::getTotalOrders).last("LIMIT 5"));
        List<Map<String, Object>> out = new ArrayList<>();
        for (WorkerProfile p : profiles) {
            User u = userMapper.selectById(p.getUserId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", u == null ? "#" + p.getUserId() : u.getName());
            item.put("orders", p.getTotalOrders() == null ? 0 : p.getTotalOrders());
            item.put("rating", p.getRatingAvg());
            out.add(item);
        }
        return out;
    }
}
