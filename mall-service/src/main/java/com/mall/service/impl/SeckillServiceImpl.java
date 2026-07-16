package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.constant.RedisKeyConstant;
import com.mall.common.exception.BusinessException;
import com.mall.model.entity.OmsOrder;
import com.mall.model.entity.OmsOrderItem;
import com.mall.model.entity.PmsSeckillProduct;
import com.mall.model.entity.PmsSku;
import com.mall.model.mapper.OmsOrderItemMapper;
import com.mall.model.mapper.OmsOrderMapper;
import com.mall.model.mapper.PmsSeckillProductMapper;
import com.mall.model.mapper.PmsSkuMapper;
import com.mall.service.SeckillService;
import com.mall.service.util.OrderSnGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {

    private final PmsSeckillProductMapper seckillProductMapper;
    private final OmsOrderMapper orderMapper;
    private final OmsOrderItemMapper orderItemMapper;
    private final PmsSkuMapper skuMapper;
    private final OrderSnGenerator orderSnGenerator;
    private final StringRedisTemplate stringRedisTemplate;

    private DefaultRedisScript<Long> seckillDeductScript;

    private static final String SECKILL_LUA_SCRIPT = """
            local stockKey = KEYS[1]
            local limitKey = KEYS[2]
            local quantity = tonumber(ARGV[2])
            local stock = tonumber(redis.call('GET', stockKey))
            if stock == nil or stock < quantity then
                return 0
            end
            redis.call('DECRBY', stockKey, quantity)
            redis.call('INCRBY', limitKey, 1)
            return 1
            """;

    @PostConstruct
    public void init() {
        seckillDeductScript = new DefaultRedisScript<>();
        seckillDeductScript.setScriptText(SECKILL_LUA_SCRIPT);
        seckillDeductScript.setResultType(Long.class);
        preload();
    }

    @Override
    public void preload() {
        List<PmsSeckillProduct> products = seckillProductMapper.selectList(
                new LambdaQueryWrapper<PmsSeckillProduct>()
                        .eq(PmsSeckillProduct::getStatus, 1)
        );
        for (PmsSeckillProduct p : products) {
            stringRedisTemplate.opsForValue().set(
                    RedisKeyConstant.SECKILL_STOCK_PREFIX + p.getId(),
                    String.valueOf(p.getStock())
            );
            stringRedisTemplate.opsForValue().set(
                    RedisKeyConstant.SECKILL_LIMIT_PREFIX + p.getId(),
                    "0"
            );
            log.info("预加载秒杀商品到 Redis: id={}, stock={}", p.getId(), p.getStock());
        }
    }

    @Override
    public String execute(Long memberId, Long productId) {
        PmsSeckillProduct seckillProduct = seckillProductMapper.selectById(productId);
        if (seckillProduct == null || seckillProduct.getStatus() != 1) {
            throw new BusinessException("秒杀商品不存在或已结束");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(seckillProduct.getStartTime()) || now.isAfter(seckillProduct.getEndTime())) {
            throw new BusinessException("不在秒杀时间范围内");
        }

        // Lua 脚本原子扣减 Redis 库存
        Long result = stringRedisTemplate.execute(
                seckillDeductScript,
                java.util.List.of(
                        RedisKeyConstant.SECKILL_STOCK_PREFIX + productId,
                        RedisKeyConstant.SECKILL_LIMIT_PREFIX + productId
                ),
                memberId.toString(), "1"
        );
        if (result == null || result == 0) {
            throw new BusinessException("商品已抢光");
        }

        try {
            // 数据库乐观锁扣减库存
            int rows = seckillProductMapper.deductStock(productId, 1);
            if (rows == 0) {
                throw new BusinessException("库存扣减失败");
            }

            // 创建秒杀订单
            String orderSn = orderSnGenerator.generate();
            OmsOrder order = new OmsOrder();
            order.setOrderSn(orderSn);
            order.setMemberId(memberId);
            order.setTotalAmount(seckillProduct.getSeckillPrice());
            order.setPayAmount(seckillProduct.getSeckillPrice());
            order.setFreightAmount(BigDecimal.ZERO);
            order.setCouponAmount(BigDecimal.ZERO);
            order.setPayType(0);
            order.setStatus(0);
            order.setNote("秒杀订单");
            orderMapper.insert(order);

            // 创建订单明细
            PmsSku sku = skuMapper.selectById(seckillProduct.getSkuId());
            OmsOrderItem item = new OmsOrderItem();
            item.setOrderId(order.getId());
            item.setOrderSn(orderSn);
            item.setProductId(sku != null ? sku.getSpuId() : null);
            item.setProductSkuId(seckillProduct.getSkuId());
            item.setProductName(seckillProduct.getName());
            item.setProductPrice(seckillProduct.getSeckillPrice());
            item.setProductQuantity(1);
            item.setTotalPrice(seckillProduct.getSeckillPrice());
            orderItemMapper.insert(item);

            log.info("秒杀成功: memberId={}, productId={}, orderSn={}", memberId, productId, orderSn);
            return orderSn;
        } catch (Exception e) {
            // 回滚 Redis 库存
            stringRedisTemplate.opsForValue().increment(RedisKeyConstant.SECKILL_STOCK_PREFIX + productId);
            throw e;
        }
    }

    @Override
    public List<PmsSeckillProduct> listActive() {
        return seckillProductMapper.selectList(
                new LambdaQueryWrapper<PmsSeckillProduct>()
                        .eq(PmsSeckillProduct::getStatus, 1)
                        .le(PmsSeckillProduct::getStartTime, LocalDateTime.now())
                        .ge(PmsSeckillProduct::getEndTime, LocalDateTime.now())
        );
    }
}
