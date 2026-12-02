package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.entity.Evaluation;
import com.wenda.lighting.entity.Skill;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.entity.WorkerProfile;
import com.wenda.lighting.entity.WorkerSkill;
import com.wenda.lighting.mapper.SkillMapper;
import com.wenda.lighting.mapper.UserMapper;
import com.wenda.lighting.mapper.WorkOrderMapper;
import com.wenda.lighting.mapper.WorkerProfileMapper;
import com.wenda.lighting.mapper.WorkerSkillMapper;
import com.wenda.lighting.statemachine.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorkerService {

    private static final List<String> ACTIVE_STATUSES =
            List.of(OrderStatus.ASSIGNED.name(), OrderStatus.ACCEPTED.name(), OrderStatus.SERVING.name());
    private static final List<String> DONE_STATUSES =
            List.of(OrderStatus.COMPLETED.name(), OrderStatus.EVALUATED.name());

    private final UserMapper userMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final WorkerSkillMapper workerSkillMapper;
    private final SkillMapper skillMapper;
    private final WorkOrderMapper workOrderMapper;
    private final EvaluationService evaluationService;

    public Map<String, Object> profile(Long userId) {
        WorkerProfile p = requireProfile(userId);
        User u = userMapper.selectById(userId);
        Map<String, Object> item = new HashMap<>();
        item.put("userId", userId);
        item.put("name", u == null ? null : u.getName());
        item.put("phone", u == null ? null : u.getPhone());
        item.put("onDuty", p.getOnDuty());
        item.put("residentAddress", p.getResidentAddress());
        item.put("lng", p.getLng());
        item.put("lat", p.getLat());
        item.put("ratingAvg", p.getRatingAvg());
        item.put("ratingCount", p.getRatingCount());
        item.put("totalOrders", p.getTotalOrders());
        item.put("avgResponseMinutes", p.getAvgResponseMinutes());
        item.put("skills", skillsOf(userId));
        return item;
    }

    @Transactional
    public void setOnDuty(Long userId, int onDuty) {
        WorkerProfile p = requireProfile(userId);
        p.setOnDuty(onDuty == 1 ? 1 : 0);
        workerProfileMapper.updateById(p);
    }

    public Map<String, Object> performance(Long userId) {
        WorkerProfile p = requireProfile(userId);
        List<WorkOrder> orders = workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getWorkerId, userId));
        long active = orders.stream().filter(o -> ACTIVE_STATUSES.contains(o.getStatus())).count();
        long done = orders.stream().filter(o -> DONE_STATUSES.contains(o.getStatus())).count();
        long cancelled = orders.stream().filter(o -> OrderStatus.CANCELLED.name().equals(o.getStatus())).count();
        BigDecimal income = orders.stream()
                .filter(o -> DONE_STATUSES.contains(o.getStatus()) && o.getTotalFee() != null)
                .map(WorkOrder::getTotalFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<Evaluation> evaluations = evaluationService.listByWorker(userId);

        Map<String, Object> item = new HashMap<>();
        item.put("onDuty", p.getOnDuty());
        item.put("ratingAvg", p.getRatingAvg());
        item.put("ratingCount", p.getRatingCount());
        item.put("totalOrders", p.getTotalOrders());
        item.put("avgResponseMinutes", p.getAvgResponseMinutes());
        item.put("activeOrders", active);
        item.put("doneOrders", done);
        item.put("cancelledOrders", cancelled);
        item.put("totalIncome", income);
        item.put("evaluations", evaluations);
        return item;
    }

    private List<Map<String, Object>> skillsOf(Long workerId) {
        List<Long> ids = workerSkillMapper.selectList(
                        new LambdaQueryWrapper<WorkerSkill>().eq(WorkerSkill::getWorkerId, workerId))
                .stream().map(WorkerSkill::getSkillId).toList();
        List<Map<String, Object>> skills = new ArrayList<>();
        for (Long id : ids) {
            Skill s = skillMapper.selectById(id);
            if (s != null) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", s.getId());
                m.put("name", s.getName());
                skills.add(m);
            }
        }
        return skills;
    }

    private WorkerProfile requireProfile(Long userId) {
        WorkerProfile p = workerProfileMapper.selectOne(
                new LambdaQueryWrapper<WorkerProfile>().eq(WorkerProfile::getUserId, userId));
        if (p == null) {
            throw new BizException(2041, "师傅档案不存在");
        }
        return p;
    }
}