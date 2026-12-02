package com.wenda.lighting.task;

import com.wenda.lighting.config.TimeoutAlertProperties;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.service.WorkOrderService;
import com.wenda.lighting.statemachine.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimeoutAlertTask {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private final WorkOrderService workOrderService;
    private final TimeoutAlertProperties props;

    @Scheduled(fixedDelayString = "${app.timeout-alert.scan-interval-minutes}", timeUnit = TimeUnit.MINUTES)
    public void scan() {
        LocalDateTime now = LocalDateTime.now();
        int hit = 0;
        hit += alertPendingAssign(now);
        hit += alertAssignedNoResponse(now);
        hit += alertCheckinOverdue(now);
        hit += alertQuoteConfirm(now);
        if (hit > 0) {
            log.info("超时预警扫描完成，新增预警 {} 条", hit);
        }
    }

    private int alertPendingAssign(LocalDateTime now) {
        LocalDateTime deadline = now.minusHours(props.getPendingAssignHours());
        return doAlert(OrderStatus.PENDING_ASSIGN.name(),
                "TIMEOUT_PENDING_ASSIGN",
                o -> o.getCreateTime() != null && o.getCreateTime().isBefore(deadline),
                o -> "工单自 " + fmt(o.getCreateTime()) + " 起已超过 " + props.getPendingAssignHours()
                        + " 小时仍未指派，请尽快派单");
    }

    private int alertAssignedNoResponse(LocalDateTime now) {
        LocalDateTime deadline = now.minusHours(props.getAssignedNoResponseHours());
        return doAlert(OrderStatus.ASSIGNED.name(),
                "TIMEOUT_NO_RESPONSE",
                o -> o.getUpdateTime() != null && o.getUpdateTime().isBefore(deadline),
                o -> "已指派给师傅 #" + o.getWorkerId() + " 超过 " + props.getAssignedNoResponseHours()
                        + " 小时未接单响应");
    }

    private int alertCheckinOverdue(LocalDateTime now) {
        LocalDateTime deadline = now.minusMinutes(props.getCheckinGraceMinutes());
        return doAlert(OrderStatus.ACCEPTED.name(),
                "TIMEOUT_CHECKIN",
                o -> o.getCheckinTime() == null && o.getAppointmentStart() != null
                        && o.getAppointmentStart().isBefore(deadline),
                o -> "约定 " + fmt(o.getAppointmentStart()) + " 上门，已超过宽限 "
                        + props.getCheckinGraceMinutes() + " 分钟仍未签到");
    }

    private int alertQuoteConfirm(LocalDateTime now) {
        LocalDateTime deadline = now.minusHours(props.getQuoteConfirmHours());
        return doAlert(OrderStatus.PENDING_CONFIRM.name(),
                "TIMEOUT_CONFIRM",
                o -> o.getQuoteTime() != null && o.getQuoteTime().isBefore(deadline),
                o -> "师傅 " + fmt(o.getQuoteTime()) + " 已报价，客户超过 " + props.getQuoteConfirmHours()
                        + " 小时未验收确认");
    }

    private int doAlert(String status, String rule,
                        java.util.function.Predicate<WorkOrder> match,
                        java.util.function.Function<WorkOrder, String> message) {
        List<WorkOrder> orders = workOrderService.listByStatus(status);
        int count = 0;
        for (WorkOrder o : orders) {
            if (match.test(o) && workOrderService.addSystemAlert(o, rule, message.apply(o))) {
                count++;
            }
        }
        return count;
    }

    private String fmt(LocalDateTime t) {
        return t == null ? "-" : t.format(FMT);
    }
}
