package com.mall.app.controller;

import com.mall.common.result.Result;
import com.mall.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 发起支付（获取支付页面 URL）
     * 真实场景返回支付宝页面的 HTML 表单，模拟场景返回 URL
     */
    @PostMapping("/create")
    public Result<String> createPayment(@RequestParam String orderSn,
                                        @RequestParam BigDecimal amount,
                                        @RequestParam(defaultValue = "订单支付") String subject) {
        return Result.success(paymentService.createPayment(orderSn, amount, subject));
    }

    /**
     * 模拟支付完成（用户点击支付后调用）
     */
    @PostMapping("/mock-pay")
    public Result<String> mockPay(@RequestParam String orderSn) {
        // 模拟支付宝异步回调
        paymentService.handleCallback(orderSn, "TRADE_SUCCESS");
        return Result.success("支付成功");
    }

    /**
     * 支付宝异步回调接口（真实环境使用）
     * 真实场景：支付宝服务器 POST 此接口，携带支付结果参数
     */
    @PostMapping("/callback")
    public String paymentCallback(@RequestParam String orderSn,
                                  @RequestParam String tradeStatus) {
        // 真实场景需要：1.验签 2.幂等处理 3.更新订单
        paymentService.handleCallback(orderSn, tradeStatus);
        return "success"; // 支付宝要求返回 success 字符串
    }
}
