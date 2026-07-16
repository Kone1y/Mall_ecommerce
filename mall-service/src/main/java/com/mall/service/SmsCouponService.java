package com.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.model.entity.SmsCoupon;
import com.mall.model.entity.SmsCouponHistory;

import java.math.BigDecimal;
import java.util.List;

public interface SmsCouponService {

    PageResult<SmsCoupon> list(int pageNum, int pageSize, Integer type, Integer status);

    void create(SmsCoupon coupon);

    void receive(Long memberId, Long couponId);

    List<SmsCoupon> listAvailable(Long memberId);

    List<SmsCouponHistory> listMyCoupons(Long memberId, Integer status);

    BigDecimal calculateDiscount(Long memberId, Long couponId, BigDecimal totalAmount);

    void useCoupon(Long memberId, Long couponId, Long orderId);
}
