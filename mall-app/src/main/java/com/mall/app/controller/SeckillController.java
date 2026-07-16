package com.mall.app.controller;

import com.mall.common.result.Result;
import com.mall.model.entity.PmsSeckillProduct;
import com.mall.service.SeckillService;
import com.google.common.util.concurrent.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    // Guava RateLimiter 单机限流：每秒 50 个请求
    private final RateLimiter rateLimiter = RateLimiter.create(50);

    @GetMapping("/list")
    public Result<List<PmsSeckillProduct>> list() {
        return Result.success(seckillService.listActive());
    }

    @PostMapping("/execute/{productId}")
    public Result<String> execute(@PathVariable Long productId) {
        if (!rateLimiter.tryAcquire()) {
            throw new RuntimeException("系统繁忙，请稍后再试");
        }
        String orderSn = seckillService.execute(1L, productId);
        return Result.success(orderSn);
    }
}
