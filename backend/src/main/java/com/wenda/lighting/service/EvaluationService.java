package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.entity.Evaluation;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.entity.WorkerProfile;
import com.wenda.lighting.mapper.EvaluationMapper;
import com.wenda.lighting.mapper.WorkerProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationMapper evaluationMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final WorkOrderService workOrderService;

    @Transactional
    public Evaluation submit(Long customerId, Long orderId, int score, String content) {
        long exists = evaluationMapper.selectCount(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getOrderId, orderId));
        if (exists > 0) {
            throw new BizException(2020, "该工单已评价");
        }
        WorkOrder order = workOrderService.evaluate(orderId, customerId);
        Evaluation ev = new Evaluation();
        ev.setOrderId(orderId);
        ev.setCustomerId(customerId);
        ev.setWorkerId(order.getWorkerId());
        ev.setScore(score);
        ev.setContent(content);
        evaluationMapper.insert(ev);
        updateWorkerRating(order.getWorkerId(), score);
        return ev;
    }

    private void updateWorkerRating(Long workerId, int score) {
        if (workerId == null) {
            return;
        }
        WorkerProfile p = workerProfileMapper.selectOne(new LambdaQueryWrapper<WorkerProfile>()
                .eq(WorkerProfile::getUserId, workerId));
        if (p == null) {
            return;
        }
        int count = p.getRatingCount() == null ? 0 : p.getRatingCount();
        BigDecimal avg = p.getRatingAvg() == null ? new BigDecimal("5.00") : p.getRatingAvg();
        BigDecimal newAvg = avg.multiply(BigDecimal.valueOf(count))
                .add(BigDecimal.valueOf(score))
                .divide(BigDecimal.valueOf(count + 1), 2, RoundingMode.HALF_UP);
        p.setRatingAvg(newAvg);
        p.setRatingCount(count + 1);
        p.setTotalOrders((p.getTotalOrders() == null ? 0 : p.getTotalOrders()) + 1);
        workerProfileMapper.updateById(p);
    }

    public List<Evaluation> listByWorker(Long workerId) {
        return evaluationMapper.selectList(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getWorkerId, workerId)
                .orderByDesc(Evaluation::getId));
    }
}
