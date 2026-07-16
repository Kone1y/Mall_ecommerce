package com.mall.service.impl;

import com.mall.model.entity.OmsOrder;
import com.mall.model.mapper.OmsOrderMapper;
import com.mall.service.OmsOrderService;
import com.mall.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 模拟支付实现。
 * 面试时可说明：真实环境替换为 AlipayServiceImpl，调用支付宝沙箱 SDK 即可，
 * 架构不变（PaymentService 接口 + 异步回调更新订单状态）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final OmsOrderService orderService;
    private final OmsOrderMapper orderMapper;

    @Override
    public String createPayment(String orderSn, BigDecimal amount, String subject) {
        OmsOrder order = orderService.getByOrderSn(orderSn);
        if (order == null || order.getStatus() != 0) {
            throw new RuntimeException("订单不存在或状态不允许支付");
        }
        // 真实场景：调用 AlipayClient.pageExecute() 返回 HTML 表单，用户跳转支付宝支付
        // 模拟场景：直接返回支付页面的模拟 URL
        String payUrl = "http://localhost:8081/payment/mock-pay?orderSn=" + orderSn + "&amount=" + amount;
        log.info("创建支付单: orderSn={}, amount={}, payUrl={}", orderSn, amount, payUrl);
        return payUrl;
    }

    @Override
    public void handleCallback(String orderSn, String tradeStatus) {
        if ("TRADE_SUCCESS".equals(tradeStatus)) {
            OmsOrder order = orderService.getByOrderSn(orderSn);
            if (order != null && order.getStatus() == 0) {
                order.setStatus(1); // 待发货
                order.setPayType(1); // 支付宝
                orderMapper.updateById(order);
                log.info("支付成功，更新订单状态: orderSn={}", orderSn);
            }
        }
    }
}
