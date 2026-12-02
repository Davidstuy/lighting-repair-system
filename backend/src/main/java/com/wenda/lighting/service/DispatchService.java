package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.config.DispatchProperties;
import com.wenda.lighting.dispatch.DispatchEngine;
import com.wenda.lighting.dispatch.GeoUtil;
import com.wenda.lighting.entity.DispatchRecord;
import com.wenda.lighting.entity.ServiceTypeSkill;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.entity.WorkerProfile;
import com.wenda.lighting.entity.WorkerSkill;
import com.wenda.lighting.mapper.DispatchRecordMapper;
import com.wenda.lighting.mapper.ServiceTypeSkillMapper;
import com.wenda.lighting.mapper.WorkOrderMapper;
import com.wenda.lighting.mapper.WorkerProfileMapper;
import com.wenda.lighting.mapper.WorkerSkillMapper;
import com.wenda.lighting.statemachine.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DispatchService {

    private static final List<String> ACTIVE_STATUSES =
            List.of(OrderStatus.ASSIGNED.name(), OrderStatus.ACCEPTED.name(), OrderStatus.SERVING.name());

    private final WorkOrderMapper workOrderMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final WorkerSkillMapper workerSkillMapper;
    private final ServiceTypeSkillMapper serviceTypeSkillMapper;
    private final DispatchRecordMapper dispatchRecordMapper;
    private final DispatchProperties properties;

    public record Recommendation(long workerId, double score, Map<String, Double> factors) {
    }

    @Transactional
    public List<Recommendation> recommend(Long orderId) {
        WorkOrder order = getOrder(orderId);
        Set<Long> requiredSkills = skillsOf(order.getServiceTypeId());
        List<WorkerProfile> pool = workerProfileMapper.selectList(
                new LambdaQueryWrapper<WorkerProfile>().eq(WorkerProfile::getOnDuty, 1));

        List<DispatchEngine.Candidate> candidates = pool.stream()
                .filter(p -> p.getLng() != null && p.getLat() != null)
                .filter(p -> workerHasRequiredSkills(p.getUserId(), requiredSkills))
                .map(p -> new DispatchEngine.Candidate(
                        p.getUserId(),
                        countActiveOrders(p.getUserId()),
                        distanceKm(order, p),
                        p.getRatingAvg().doubleValue(),
                        p.getAvgResponseMinutes()))
                .toList();

        if (candidates.isEmpty()) {
            throw new BizException(2001, "当前无满足技能与在岗条件的师傅可推荐");
        }

        DispatchEngine engine = new DispatchEngine(
                properties.getWeights().getLoad(),
                properties.getWeights().getDistance(),
                properties.getWeights().getRating(),
                properties.getWeights().getResponse());

        List<DispatchEngine.Scored> ranked = engine.rank(candidates, properties.getTopN());
        dispatchRecordMapper.delete(new LambdaQueryWrapper<DispatchRecord>()
                .eq(DispatchRecord::getOrderId, orderId)
                .eq(DispatchRecord::getAdopted, 0));

        int rank = 1;
        List<Recommendation> result = new java.util.ArrayList<>();
        for (DispatchEngine.Scored s : ranked) {
            DispatchRecord record = new DispatchRecord();
            record.setOrderId(orderId);
            record.setWorkerId(s.workerId());
            record.setScore(BigDecimal.valueOf(s.score()).setScale(4, java.math.RoundingMode.HALF_UP));
            record.setRankNo(rank++);
            record.setAdopted(0);
            record.setStrategy("weighted");
            record.setFactorSnapshot(String.format(
                    "{\"load\":%.4f,\"distance\":%.4f,\"rating\":%.4f,\"response\":%.4f}",
                    s.loadNorm(), s.distanceNorm(), s.ratingNorm(), s.responseNorm()));
            dispatchRecordMapper.insert(record);
            result.add(new Recommendation(s.workerId(), s.score(),
                    Map.of("load", s.loadNorm(), "distance", s.distanceNorm(),
                            "rating", s.ratingNorm(), "response", s.responseNorm())));
        }
        return result;
    }

    private WorkOrder getOrder(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(2002, "工单不存在");
        }
        return order;
    }

    private Set<Long> skillsOf(Long serviceTypeId) {
        return serviceTypeSkillMapper.selectList(new LambdaQueryWrapper<ServiceTypeSkill>()
                        .eq(ServiceTypeSkill::getServiceTypeId, serviceTypeId))
                .stream().map(ServiceTypeSkill::getSkillId).collect(java.util.stream.Collectors.toSet());
    }

    private boolean workerHasRequiredSkills(Long workerId, Set<Long> required) {
        if (required.isEmpty()) {
            return true;
        }
        Set<Long> owned = new HashSet<>(workerSkillMapper.selectList(
                        new LambdaQueryWrapper<WorkerSkill>().eq(WorkerSkill::getWorkerId, workerId))
                .stream().map(WorkerSkill::getSkillId).toList());
        return owned.containsAll(required);
    }

    private long countActiveOrders(Long workerId) {
        return workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getWorkerId, workerId)
                .in(WorkOrder::getStatus, ACTIVE_STATUSES));
    }

    private double distanceKm(WorkOrder order, WorkerProfile profile) {
        if (order.getLng() == null || order.getLat() == null) {
            return 50.0;
        }
        return GeoUtil.haversineKm(
                profile.getLng().doubleValue(), profile.getLat().doubleValue(),
                order.getLng().doubleValue(), order.getLat().doubleValue());
    }
}
