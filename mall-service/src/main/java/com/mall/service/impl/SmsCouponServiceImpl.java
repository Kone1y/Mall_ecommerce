package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.constant.RedisKeyConstant;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.model.entity.SmsCoupon;
import com.mall.model.entity.SmsCouponHistory;
import com.mall.model.mapper.SmsCouponHistoryMapper;
import com.mall.model.mapper.SmsCouponMapper;
import com.mall.service.SmsCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SmsCouponServiceImpl implements SmsCouponService {

    private final SmsCouponMapper couponMapper;
    private final SmsCouponHistoryMapper couponHistoryMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public PageResult<SmsCoupon> list(int pageNum, int pageSize, Integer type, Integer status) {
        LambdaQueryWrapper<SmsCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(type != null, SmsCoupon::getType, type)
               .eq(status != null, SmsCoupon::getStatus, status)
               .orderByDesc(SmsCoupon::getCreateTime);
        Page<SmsCoupon> page = couponMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    @Override
    public void create(SmsCoupon coupon) {
        couponMapper.insert(coupon);
        // 同步库存到 Redis（用于后续领取时的原子扣减）
        stringRedisTemplate.opsForValue().set(
                RedisKeyConstant.COUPON_STOCK_PREFIX + coupon.getId(),
                String.valueOf(coupon.getPublishCount())
        );
    }

    @Override
    public void receive(Long memberId, Long couponId) {
        SmsCoupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new BusinessException("优惠券不存在或已停用");
        }
        if (LocalDateTime.now().isBefore(coupon.getStartTime()) || LocalDateTime.now().isAfter(coupon.getEndTime())) {
            throw new BusinessException("不在领取时间内");
        }

        // 检查限领数量
        Long receivedCount = couponHistoryMapper.selectCount(
                new LambdaQueryWrapper<SmsCouponHistory>()
                        .eq(SmsCouponHistory::getMemberId, memberId)
                        .eq(SmsCouponHistory::getCouponId, couponId)
        );
        if (receivedCount >= coupon.getPerLimit()) {
            throw new BusinessException("超出领取上限（每人限领" + coupon.getPerLimit() + "张）");
        }

        // Redis 预扣减库存（原子 DECR）
        String stockKey = RedisKeyConstant.COUPON_STOCK_PREFIX + couponId;
        Long remaining = stringRedisTemplate.opsForValue().decrement(stockKey);
        if (remaining == null || remaining < 0) {
            // 回滚
            stringRedisTemplate.opsForValue().increment(stockKey);
            throw new BusinessException("优惠券已抢光");
        }

        // 写入领取记录
        SmsCouponHistory history = new SmsCouponHistory();
        history.setCouponId(couponId);
        history.setMemberId(memberId);
        history.setGetTime(LocalDateTime.now());
        history.setStatus(0); // 未使用
        couponHistoryMapper.insert(history);

        // 更新已领取数
        coupon.setUseCount(coupon.getUseCount() + 1);
        couponMapper.updateById(coupon);
    }

    @Override
    public List<SmsCoupon> listAvailable(Long memberId) {
        // 查询所有进行中的优惠券
        return couponMapper.selectList(
                new LambdaQueryWrapper<SmsCoupon>()
                        .eq(SmsCoupon::getStatus, 1)
                        .le(SmsCoupon::getStartTime, LocalDateTime.now())
                        .ge(SmsCoupon::getEndTime, LocalDateTime.now())
        );
    }

    @Override
    public List<SmsCouponHistory> listMyCoupons(Long memberId, Integer status) {
        LambdaQueryWrapper<SmsCouponHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsCouponHistory::getMemberId, memberId)
               .eq(status != null, SmsCouponHistory::getStatus, status)
               .orderByDesc(SmsCouponHistory::getGetTime);
        return couponHistoryMapper.selectList(wrapper);
    }

    @Override
    public BigDecimal calculateDiscount(Long memberId, Long couponId, BigDecimal totalAmount) {
        SmsCoupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (totalAmount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BusinessException("未达到优惠券使用门槛（满" + coupon.getMinAmount() + "可用）");
        }

        if (coupon.getType() == 0) {
            // 满减券
            return totalAmount.compareTo(coupon.getMinAmount()) >= 0 ? coupon.getAmount() : BigDecimal.ZERO;
        } else {
            // 折扣券：amount 字段存折扣比例（如 0.9 表示 9 折）
            return totalAmount.multiply(BigDecimal.ONE.subtract(coupon.getAmount()));
        }
    }

    @Override
    public void useCoupon(Long memberId, Long couponId, Long orderId) {
        SmsCouponHistory history = couponHistoryMapper.selectOne(
                new LambdaQueryWrapper<SmsCouponHistory>()
                        .eq(SmsCouponHistory::getMemberId, memberId)
                        .eq(SmsCouponHistory::getCouponId, couponId)
                        .eq(SmsCouponHistory::getStatus, 0)
                        .last("LIMIT 1")
        );
        if (history == null) {
            throw new BusinessException("优惠券不可用");
        }
        history.setStatus(1); // 已使用
        history.setUseTime(LocalDateTime.now());
        history.setOrderId(orderId);
        couponHistoryMapper.updateById(history);
    }
}
