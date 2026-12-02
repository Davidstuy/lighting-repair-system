package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.entity.WorkOrder;
import com.wenda.lighting.mapper.UserMapper;
import com.wenda.lighting.mapper.WorkOrderMapper;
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
public class AdminCustomerService {

    private static final List<String> DONE_STATUSES =
            List.of(OrderStatus.COMPLETED.name(), OrderStatus.EVALUATED.name());

    private final UserMapper userMapper;
    private final WorkOrderMapper workOrderMapper;

    public List<Map<String, Object>> list(String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getRole, User.ROLE_CUSTOMER)
                .orderByDesc(User::getId);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getName, keyword).or().like(User::getPhone, keyword));
        }
        List<User> customers = userMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : customers) {
            Map<String, Object> item = baseInfo(u);
            List<WorkOrder> orders = ordersOf(u.getId());
            item.put("totalOrders", orders.size());
            item.put("doneOrders", orders.stream().filter(o -> DONE_STATUSES.contains(o.getStatus())).count());
            item.put("totalSpend", orders.stream()
                    .filter(o -> DONE_STATUSES.contains(o.getStatus()) && o.getTotalFee() != null)
                    .map(WorkOrder::getTotalFee)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            result.add(item);
        }
        return result;
    }

    public Map<String, Object> detail(Long userId) {
        User u = requireCustomer(userId);
        Map<String, Object> item = baseInfo(u);
        List<WorkOrder> orders = ordersOf(userId);
        item.put("totalOrders", orders.size());
        item.put("doneOrders", orders.stream().filter(o -> DONE_STATUSES.contains(o.getStatus())).count());
        item.put("totalSpend", orders.stream()
                .filter(o -> DONE_STATUSES.contains(o.getStatus()) && o.getTotalFee() != null)
                .map(WorkOrder::getTotalFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        item.put("orders", orders);
        return item;
    }

    @Transactional
    public void setStatus(Long userId, int status) {
        User u = requireCustomer(userId);
        u.setStatus(status == 1 ? 1 : 0);
        userMapper.updateById(u);
    }

    private Map<String, Object> baseInfo(User u) {
        Map<String, Object> item = new HashMap<>();
        item.put("userId", u.getId());
        item.put("name", u.getName());
        item.put("phone", u.getPhone());
        item.put("avatar", u.getAvatar());
        item.put("status", u.getStatus());
        item.put("createTime", u.getCreateTime());
        return item;
    }

    private List<WorkOrder> ordersOf(Long customerId) {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getCustomerId, customerId)
                .orderByDesc(WorkOrder::getId));
    }

    private User requireCustomer(Long userId) {
        User u = userMapper.selectById(userId);
        if (u == null || !User.ROLE_CUSTOMER.equals(u.getRole())) {
            throw new BizException(2043, "客户不存在");
        }
        return u;
    }
}