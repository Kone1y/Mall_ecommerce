package com.mall.service;

import java.math.BigDecimal;

public interface PaymentService {

    String createPayment(String orderSn, BigDecimal amount, String subject);

    void handleCallback(String orderSn, String tradeStatus);
}
