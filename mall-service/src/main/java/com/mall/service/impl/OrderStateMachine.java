package com.mall.service.impl;

import com.mall.common.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class OrderStateMachine {

    private static final Map<Integer, Set<Integer>> TRANSITIONS = Map.of(
        0, Set.of(1, 4), // 待支付 → 已支付 / 已关闭
        1, Set.of(2),    // 待发货 → 已发货
        2, Set.of(3),    // 已发货 → 已完成
        3, Set.of(),     // 已完成（终态）
        4, Set.of()      // 已关闭（终态）
    );

    public void checkTransition(int currentStatus, int targetStatus) {
        Set<Integer> allowed = TRANSITIONS.get(currentStatus);
        if (allowed == null || !allowed.contains(targetStatus)) {
            throw new BusinessException("订单状态不允许从 " + currentStatus + " 转换到 " + targetStatus);
        }
    }
}
