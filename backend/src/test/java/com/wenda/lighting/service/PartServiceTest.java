package com.wenda.lighting.service;

import com.wenda.lighting.common.BizException;
import com.wenda.lighting.entity.Part;
import com.wenda.lighting.entity.PartRequest;
import com.wenda.lighting.entity.StockRecord;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.mapper.PartMapper;
import com.wenda.lighting.mapper.PartRequestMapper;
import com.wenda.lighting.mapper.StockRecordMapper;
import com.wenda.lighting.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartServiceTest {

    @Mock PartMapper partMapper;
    @Mock PartRequestMapper partRequestMapper;
    @Mock StockRecordMapper stockRecordMapper;
    @Mock WorkOrderService workOrderService;
    @Mock UserMapper userMapper;
    @InjectMocks PartService partService;

    private PartRequest pendingRequest() {
        PartRequest r = new PartRequest();
        r.setId(100L);
        r.setOrderId(6L);
        r.setWorkerId(11L);
        r.setPartId(1L);
        r.setQty(5);
        r.setAmount(new BigDecimal("175.00"));
        r.setStatus(PartRequest.PENDING);
        return r;
    }

    private Part part(int stock, int threshold, String salePrice) {
        Part p = new Part();
        p.setId(1L);
        p.setName("LED驱动电源");
        p.setStock(stock);
        p.setWarnThreshold(threshold);
        p.setSalePrice(new BigDecimal(salePrice));
        return p;
    }

    @Test
    void approveClaimsThenDeductsAndWritesOutRecord() {
        PartRequest req = pendingRequest();
        when(partRequestMapper.selectById(100L)).thenReturn(req);
        when(partRequestMapper.claimApprove(100L, 1L)).thenReturn(1);
        when(partMapper.deductStock(1L, 5)).thenReturn(1);
        when(partMapper.selectById(1L)).thenReturn(part(45, 10, "35.00"));

        boolean low = partService.approve(100L, 1L);

        assertThat(low).isFalse();
        verify(partRequestMapper).claimApprove(100L, 1L);
        ArgumentCaptor<StockRecord> rec = ArgumentCaptor.forClass(StockRecord.class);
        verify(stockRecordMapper).insert(rec.capture());
        assertThat(rec.getValue().getChangeType()).isEqualTo(StockRecord.OUT_REQUEST);
        assertThat(rec.getValue().getQty()).isEqualTo(-5);
        assertThat(rec.getValue().getOrderId()).isEqualTo(6L);
        assertThat(rec.getValue().getRequestId()).isEqualTo(100L);
    }

    @Test
    void approveFlagsLowStockAfterDeduction() {
        when(partRequestMapper.selectById(100L)).thenReturn(pendingRequest());
        when(partRequestMapper.claimApprove(100L, 1L)).thenReturn(1);
        when(partMapper.deductStock(1L, 5)).thenReturn(1);
        when(partMapper.selectById(1L)).thenReturn(part(8, 10, "35.00"));

        assertThat(partService.approve(100L, 1L)).isTrue();
    }

    @Test
    void approveWithInsufficientStockThrowsAndDoesNotWriteRecord() {
        when(partRequestMapper.selectById(100L)).thenReturn(pendingRequest());
        when(partRequestMapper.claimApprove(100L, 1L)).thenReturn(1);
        when(partMapper.deductStock(1L, 5)).thenReturn(0);

        assertThatThrownBy(() -> partService.approve(100L, 1L))
                .isInstanceOf(BizException.class)
                .extracting(e -> ((BizException) e).getCode()).isEqualTo(2034);

        verify(stockRecordMapper, never()).insert(any(StockRecord.class));
    }

    @Test
    void concurrentApproveLosingClaimThrowsAndNeverDeducts() {
        when(partRequestMapper.selectById(100L)).thenReturn(pendingRequest());
        when(partRequestMapper.claimApprove(100L, 1L)).thenReturn(0);

        assertThatThrownBy(() -> partService.approve(100L, 1L))
                .isInstanceOf(BizException.class)
                .extracting(e -> ((BizException) e).getCode()).isEqualTo(2033);

        verify(partMapper, never()).deductStock(anyLong(), anyInt());
        verify(stockRecordMapper, never()).insert(any(StockRecord.class));
    }

    @Test
    void rejectClaimsAtomicallyAndDoesNotDeductStock() {
        when(partRequestMapper.selectById(100L)).thenReturn(pendingRequest());
        when(partRequestMapper.claimReject(100L, 1L, "库存紧张")).thenReturn(1);

        partService.reject(100L, 1L, "库存紧张");

        verify(partRequestMapper).claimReject(100L, 1L, "库存紧张");
        verify(partMapper, never()).deductStock(anyLong(), anyInt());
        verify(stockRecordMapper, never()).insert(any(StockRecord.class));
    }

    @Test
    void rejectAlreadyProcessedThrows() {
        when(partRequestMapper.selectById(100L)).thenReturn(pendingRequest());
        when(partRequestMapper.claimReject(eq(100L), eq(1L), any())).thenReturn(0);

        assertThatThrownBy(() -> partService.reject(100L, 1L, "x"))
                .isInstanceOf(BizException.class)
                .extracting(e -> ((BizException) e).getCode()).isEqualTo(2033);
    }

    @Test
    void adjustWritesDeltaRecord() {
        when(partMapper.selectById(1L)).thenReturn(part(50, 10, "35.00"));

        partService.adjust(1L, 8, 1L, "盘点亏损");

        verify(partMapper).setStock(1L, 8);
        ArgumentCaptor<StockRecord> rec = ArgumentCaptor.forClass(StockRecord.class);
        verify(stockRecordMapper).insert(rec.capture());
        assertThat(rec.getValue().getChangeType()).isEqualTo(StockRecord.ADJUST);
        assertThat(rec.getValue().getQty()).isEqualTo(-42);
    }

    @Test
    void adjustToNegativeThrows() {
        assertThatThrownBy(() -> partService.adjust(1L, -1, 1L, "x"))
                .isInstanceOf(BizException.class)
                .extracting(e -> ((BizException) e).getCode()).isEqualTo(2037);
        verify(partMapper, never()).setStock(anyLong(), anyInt());
    }

    @Test
    void createRequestComputesAmountBySalePrice() {
        WorkOrder order = new WorkOrder();
        order.setId(6L);
        order.setWorkerId(11L);
        when(workOrderService.require(6L)).thenReturn(order);
        when(partMapper.selectById(1L)).thenReturn(part(50, 10, "35.00"));

        PartRequest req = partService.createRequest(11L, 6L, 1L, 5);

        assertThat(req.getAmount()).isEqualByComparingTo("175.00");
        assertThat(req.getStatus()).isEqualTo(PartRequest.PENDING);
        verify(partRequestMapper).insert(req);
        verify(partMapper, never()).deductStock(anyLong(), anyInt());
    }

    @Test
    void createRequestForOtherWorkersOrderThrows() {
        WorkOrder order = new WorkOrder();
        order.setId(6L);
        order.setWorkerId(99L);
        when(workOrderService.require(6L)).thenReturn(order);

        assertThatThrownBy(() -> partService.createRequest(11L, 6L, 1L, 5))
                .isInstanceOf(BizException.class)
                .extracting(e -> ((BizException) e).getCode()).isEqualTo(2032);

        verify(partRequestMapper, never()).insert(any(PartRequest.class));
    }
}
