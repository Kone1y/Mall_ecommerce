package com.mall.admin.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.SmsCoupon;
import com.mall.service.SmsCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class SmsCouponController {

    private final SmsCouponService couponService;

    @GetMapping("/list")
    public Result<PageResult<SmsCoupon>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        return Result.success(couponService.list(pageNum, pageSize, type, status));
    }

    @PostMapping
    public Result<Void> create(@RequestBody SmsCoupon coupon) {
        couponService.create(coupon);
        return Result.success();
    }
}
