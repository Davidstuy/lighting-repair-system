package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.entity.Part;
import com.wenda.lighting.entity.PartRequest;
import com.wenda.lighting.entity.StockRecord;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.mapper.PartMapper;
import com.wenda.lighting.mapper.PartRequestMapper;
import com.wenda.lighting.mapper.StockRecordMapper;
import com.wenda.lighting.mapper.UserMapper;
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
public class PartService {

    private final PartMapper partMapper;
    private final PartRequestMapper partRequestMapper;
    private final StockRecordMapper stockRecordMapper;
    private final WorkOrderService workOrderService;
    private final UserMapper userMapper;

    public List<Part> listParts() {
        return partMapper.selectList(new LambdaQueryWrapper<Part>().orderByAsc(Part::getId));
    }

    public List<Part> lowStock() {
        return partMapper.selectList(new LambdaQueryWrapper<Part>()
                .apply("stock < warn_threshold")
                .orderByAsc(Part::getStock));
    }

    @Transactional
    public void stockIn(Long partId, int qty, Long operatorId, String remark) {
        if (qty <= 0) {
            throw new BizException(2030, "入库数量必须为正");
        }
        Part part = requirePart(partId);
        partMapper.addStock(partId, qty);
        writeRecord(partId, StockRecord.IN, qty, null, null, operatorId, remark);
    }

    @Transactional
    public void adjust(Long partId, int newStock, Long operatorId, String remark) {
        if (newStock < 0) {
            throw new BizException(2037, "库存不能为负");
        }
        Part part = requirePart(partId);
        int delta = newStock - part.getStock();
        partMapper.setStock(partId, newStock);
        writeRecord(partId, StockRecord.ADJUST, delta, null, null, operatorId, remark);
    }

    @Transactional
    public PartRequest createRequest(Long workerId, Long orderId, Long partId, int qty) {
        if (qty <= 0) {
            throw new BizException(2031, "领用数量必须为正");
        }
        WorkOrder order = workOrderService.require(orderId);
        if (!workerId.equals(order.getWorkerId())) {
            throw new BizException(2032, "只能为本人在服务的工单申请配件");
        }
        Part part = requirePart(partId);
        PartRequest req = new PartRequest();
        req.setOrderId(orderId);
        req.setWorkerId(workerId);
        req.setPartId(partId);
        req.setQty(qty);
        req.setAmount(part.getSalePrice().multiply(BigDecimal.valueOf(qty)));
        req.setStatus(PartRequest.PENDING);
        partRequestMapper.insert(req);
        return req;
    }

    @Transactional
    public boolean approve(Long requestId, Long adminId) {
        PartRequest req = requireRequest(requestId);
        int claimed = partRequestMapper.claimApprove(requestId, adminId);
        if (claimed == 0) {
            throw new BizException(2033, "该申请已处理");
        }
        int affected = partMapper.deductStock(req.getPartId(), req.getQty());
        if (affected == 0) {
            throw new BizException(2034, "库存不足，无法批准领用");
        }
        writeRecord(req.getPartId(), StockRecord.OUT_REQUEST, -req.getQty(),
                req.getOrderId(), req.getId(), adminId, "配件领用审批通过");
        Part part = partMapper.selectById(req.getPartId());
        return part.getStock() < part.getWarnThreshold();
    }

    @Transactional
    public void reject(Long requestId, Long adminId, String remark) {
        requireRequest(requestId);
        int claimed = partRequestMapper.claimReject(requestId, adminId, remark);
        if (claimed == 0) {
            throw new BizException(2033, "该申请已处理");
        }
    }

    public List<PartRequest> listRequests(String status) {
        LambdaQueryWrapper<PartRequest> w = new LambdaQueryWrapper<PartRequest>()
                .orderByDesc(PartRequest::getId);
        if (status != null && !status.isBlank()) {
            w.eq(PartRequest::getStatus, status);
        }
        return partRequestMapper.selectList(w);
    }

    public List<PartRequest> listByWorker(Long workerId) {
        return partRequestMapper.selectList(new LambdaQueryWrapper<PartRequest>()
                .eq(PartRequest::getWorkerId, workerId)
                .orderByDesc(PartRequest::getId));
    }

    public List<Map<String, Object>> listRequestViews(String status) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (PartRequest req : listRequests(status)) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", req.getId());
            item.put("orderId", req.getOrderId());
            item.put("workerId", req.getWorkerId());
            item.put("partId", req.getPartId());
            item.put("qty", req.getQty());
            item.put("amount", req.getAmount());
            item.put("status", req.getStatus());
            item.put("remark", req.getRemark());
            item.put("createTime", req.getCreateTime());
            item.put("approveTime", req.getApproveTime());
            Part part = partMapper.selectById(req.getPartId());
            if (part != null) {
                item.put("partName", part.getName());
                item.put("partSpec", part.getSpec());
                item.put("unit", part.getUnit());
                item.put("stock", part.getStock());
            }
            User worker = userMapper.selectById(req.getWorkerId());
            item.put("workerName", worker == null ? null : worker.getName());
            WorkOrder order = workOrderService.require(req.getOrderId());
            item.put("orderNo", order.getOrderNo());
            result.add(item);
        }
        return result;
    }

    public List<StockRecord> stockRecords(Long partId) {
        return stockRecordMapper.selectList(new LambdaQueryWrapper<StockRecord>()
                .eq(StockRecord::getPartId, partId)
                .orderByDesc(StockRecord::getId));
    }

    private void writeRecord(Long partId, String type, int qty, Long orderId,
                             Long requestId, Long operatorId, String remark) {
        StockRecord r = new StockRecord();
        r.setPartId(partId);
        r.setChangeType(type);
        r.setQty(qty);
        r.setOrderId(orderId);
        r.setRequestId(requestId);
        r.setOperatorId(operatorId);
        r.setRemark(remark);
        stockRecordMapper.insert(r);
    }

    private Part requirePart(Long partId) {
        Part part = partMapper.selectById(partId);
        if (part == null) {
            throw new BizException(2035, "配件不存在");
        }
        return part;
    }

    private PartRequest requireRequest(Long requestId) {
        PartRequest req = partRequestMapper.selectById(requestId);
        if (req == null) {
            throw new BizException(2036, "领用申请不存在");
        }
        return req;
    }
}
