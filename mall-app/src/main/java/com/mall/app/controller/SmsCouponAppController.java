package com.mall.app.controller;

import com.mall.common.result.Result;
import com.mall.model.entity.SmsCoupon;
import com.mall.model.entity.SmsCouponHistory;
import com.mall.service.SmsCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class SmsCouponAppController {

    private final SmsCouponService couponService;

    @GetMapping("/available")
    public Result<List<SmsCoupon>> listAvailable() {
        return Result.success(couponService.listAvailable(1L));
    }

    @PostMapping("/receive/{couponId}")
    public Result<Void> receive(@PathVariable Long couponId) {
        couponService.receive(1L, couponId);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<List<SmsCouponHistory>> myCoupons(@RequestParam(required = false) Integer status) {
        return Result.success(couponService.listMyCoupons(1L, status));
    }
}
