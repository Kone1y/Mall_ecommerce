package com.mall.service.listener;

import com.mall.service.OmsOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCancelListener {

    private final OmsOrderService orderService;

    @RabbitListener(queues = "order.dlx.queue")
    public void handleOrderTimeout(String orderSn) {
        log.info("收到订单超时取消消息: orderSn={}", orderSn);
        orderService.cancelOrder(orderSn, "超时未支付，自动取消");
    }
}
