package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.entity.DispatchRecord;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.entity.WorkOrderLog;
import com.wenda.lighting.mapper.DispatchRecordMapper;
import com.wenda.lighting.mapper.WorkOrderLogMapper;
import com.wenda.lighting.mapper.WorkOrderMapper;
import com.wenda.lighting.statemachine.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper workOrderLogMapper;
    private final DispatchRecordMapper dispatchRecordMapper;

    @Transactional
    public WorkOrder create(Long customerId, WorkOrder form) {
        form.setCustomerId(customerId);
        form.setOrderNo(generateOrderNo());
        form.setStatus(OrderStatus.PENDING_ASSIGN.name());
        form.setReworkCount(0);
        workOrderMapper.insert(form);
        log(form.getId(), null, OrderStatus.PENDING_ASSIGN, "提交工单", "customer", customerId, null);
        return form;
    }

    @Transactional
    public void assign(Long orderId, Long workerId, Long adminId) {
        WorkOrder order = require(orderId);
        transit(order, OrderStatus.ASSIGNED, "指派师傅#" + workerId, "admin", adminId, null);
        order.setWorkerId(workerId);
        order.setDispatchMode("assign");
        workOrderMapper.updateById(order);
        markAdopted(orderId, workerId);
    }

    @Transactional
    public void grab(Long orderId, Long workerId) {
        WorkOrder order = require(orderId);
        if (order.getStatus().equals(OrderStatus.PENDING_ASSIGN.name())) {
            order.setWorkerId(workerId);
            order.setDispatchMode("grab");
        }
        transit(order, OrderStatus.ACCEPTED, "师傅抢单/接单", "worker", workerId, null);
        workOrderMapper.updateById(order);
    }

    @Transactional
    public void reject(Long orderId, Long workerId, String reason) {
        WorkOrder order = require(orderId);
        transit(order, OrderStatus.PENDING_ASSIGN, "师傅拒单", "worker", workerId, reason);
        order.setWorkerId(null);
        workOrderMapper.updateById(order);
    }

    @Transactional
    public void checkin(Long orderId, Long workerId) {
        WorkOrder order = require(orderId);
        requireWorker(order, workerId);
        transit(order, OrderStatus.SERVING, "上门签到", "worker", workerId, null);
        order.setCheckinTime(LocalDateTime.now());
        workOrderMapper.updateById(order);
    }

    @Transactional
    public void quote(Long orderId, Long workerId, BigDecimal visitFee, BigDecimal laborFee, BigDecimal partsFee) {
        WorkOrder order = require(orderId);
        requireWorker(order, workerId);
        BigDecimal total = visitFee.add(laborFee).add(partsFee);
        transit(order, OrderStatus.PENDING_CONFIRM, "完工报价", "worker", workerId, "合计" + total);
        order.setVisitFee(visitFee);
        order.setLaborFee(laborFee);
        order.setPartsFee(partsFee);
        order.setTotalFee(total);
        order.setQuoteTime(LocalDateTime.now());
        workOrderMapper.updateById(order);
    }

    @Transactional
    public void confirm(Long orderId, Long customerId) {
        WorkOrder order = require(orderId);
        requireCustomer(order, customerId);
        transit(order, OrderStatus.PENDING_SETTLE, "客户验收确认", "customer", customerId, null);
        order.setConfirmTime(LocalDateTime.now());
        workOrderMapper.updateById(order);
    }

    @Transactional
    public void rework(Long orderId, Long customerId, String reason) {
        WorkOrder order = require(orderId);
        requireCustomer(order, customerId);
        transit(order, OrderStatus.SERVING, "驳回返工", "customer", customerId, reason);
        order.setReworkCount(order.getReworkCount() + 1);
        workOrderMapper.updateById(order);
    }

    @Transactional
    public void settle(Long orderId, Long adminId, String remark) {
        WorkOrder order = require(orderId);
        transit(order, OrderStatus.COMPLETED, "线下收款登记", "admin", adminId, remark);
        order.setSettleTime(LocalDateTime.now());
        order.setFinishTime(LocalDateTime.now());
        workOrderMapper.updateById(order);
    }

    @Transactional
    public WorkOrder evaluate(Long orderId, Long customerId) {
        WorkOrder order = require(orderId);
        requireCustomer(order, customerId);
        transit(order, OrderStatus.EVALUATED, "客户评价", "customer", customerId, null);
        workOrderMapper.updateById(order);
        return order;
    }

    @Transactional
    public void cancel(Long orderId, Long operatorId, String operatorType, String reason) {
        WorkOrder order = require(orderId);
        if (!"admin".equals(operatorType) && !order.getCustomerId().equals(operatorId)) {
            throw new BizException(2010, "无权取消该工单");
        }
        transit(order, OrderStatus.CANCELLED, "取消工单", operatorType, operatorId, reason);
        order.setCancelReason(reason);
        workOrderMapper.updateById(order);
    }

    public WorkOrder require(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(2002, "工单不存在");
        }
        return order;
    }

    public List<WorkOrder> listAll() {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .orderByDesc(WorkOrder::getId));
    }

    public List<WorkOrder> listByCustomer(Long customerId) {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getCustomerId, customerId)
                .orderByDesc(WorkOrder::getId));
    }

    public List<WorkOrder> listByWorker(Long workerId) {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getWorkerId, workerId)
                .orderByDesc(WorkOrder::getId));
    }

    public List<WorkOrder> listPendingPool() {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getStatus, OrderStatus.PENDING_ASSIGN.name())
                .orderByAsc(WorkOrder::getId));
    }

    public List<WorkOrderLog> logs(Long orderId) {
        return workOrderLogMapper.selectList(new LambdaQueryWrapper<WorkOrderLog>()
                .eq(WorkOrderLog::getOrderId, orderId)
                .orderByAsc(WorkOrderLog::getId));
    }

    public List<WorkOrder> listByStatus(String status) {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getStatus, status));
    }

    @Transactional
    public boolean addSystemAlert(WorkOrder order, String rule, String message) {
        long already = workOrderLogMapper.selectCount(new LambdaQueryWrapper<WorkOrderLog>()
                .eq(WorkOrderLog::getOrderId, order.getId())
                .eq(WorkOrderLog::getAction, rule));
        if (already > 0) {
            return false;
        }
        log(order.getId(), order.getStatus(), OrderStatus.of(order.getStatus()),
                rule, "system", null, message);
        return true;
    }

    private void transit(WorkOrder order, OrderStatus target, String action,
                         String operatorType, Long operatorId, String remark) {
        OrderStatus current = OrderStatus.of(order.getStatus());
        if (!current.canTransitTo(target)) {
            throw new BizException(2011, "状态[" + current + "]不允许流转到[" + target + "]");
        }
        order.setStatus(target.name());
        log(order.getId(), current.name(), target, action, operatorType, operatorId, remark);
    }

    private void log(Long orderId, String from, OrderStatus to, String action,
                     String operatorType, Long operatorId, String remark) {
        WorkOrderLog entry = new WorkOrderLog();
        entry.setOrderId(orderId);
        entry.setFromStatus(from);
        entry.setToStatus(to.name());
        entry.setAction(action);
        entry.setOperatorType(operatorType);
        entry.setOperatorId(operatorId);
        entry.setRemark(remark);
        workOrderLogMapper.insert(entry);
    }

    private void markAdopted(Long orderId, Long workerId) {
        DispatchRecord record = dispatchRecordMapper.selectOne(new LambdaQueryWrapper<DispatchRecord>()
                .eq(DispatchRecord::getOrderId, orderId)
                .eq(DispatchRecord::getWorkerId, workerId)
                .eq(DispatchRecord::getAdopted, 0)
                .last("LIMIT 1"));
        if (record != null) {
            record.setAdopted(1);
            dispatchRecordMapper.updateById(record);
        }
    }

    private void requireWorker(WorkOrder order, Long workerId) {
        if (order.getWorkerId() == null || !order.getWorkerId().equals(workerId)) {
            throw new BizException(2012, "该工单不属于当前师傅");
        }
    }

    private void requireCustomer(WorkOrder order, Long customerId) {
        if (!order.getCustomerId().equals(customerId)) {
            throw new BizException(2013, "该工单不属于当前客户");
        }
    }

    private String generateOrderNo() {
        return "WO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}
