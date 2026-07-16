package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.model.entity.OmsOrder;
import com.mall.model.entity.OmsOrderItem;
import com.mall.model.entity.PmsSku;
import com.mall.model.mapper.OmsOrderItemMapper;
import com.mall.model.mapper.OmsOrderMapper;
import com.mall.model.mapper.PmsSkuMapper;
import com.mall.service.OmsCartItemService;
import com.mall.service.OmsOrderService;
import com.mall.service.SmsCouponService;
import com.mall.service.dto.OrderSubmitDTO;
import com.mall.service.util.OrderSnGenerator;
import com.mall.service.vo.CartItemVO;
import com.mall.service.vo.OrderConfirmVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OmsOrderServiceImpl implements OmsOrderService {

    private final OmsOrderMapper orderMapper;
    private final OmsOrderItemMapper orderItemMapper;
    private final PmsSkuMapper skuMapper;
    private final OmsCartItemService cartItemService;
    private final OrderSnGenerator orderSnGenerator;
    private final OrderStateMachine orderStateMachine;
    private final RabbitTemplate rabbitTemplate;
    private final SmsCouponService couponService;

    @Override
    public OrderConfirmVO confirm(Long memberId) {
        List<CartItemVO> checkedItems = cartItemService.getCheckedItems(memberId);
        if (checkedItems.isEmpty()) {
            throw new BusinessException("请选择商品");
        }
        OrderConfirmVO vo = new OrderConfirmVO();
        vo.setItems(checkedItems);
        BigDecimal totalAmount = checkedItems.stream()
            .map(i -> i.getProductPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalAmount(totalAmount);
        vo.setFreightAmount(totalAmount.compareTo(new BigDecimal("99")) >= 0 ?
            BigDecimal.ZERO : new BigDecimal("10"));
        vo.setPayAmount(totalAmount.add(vo.getFreightAmount()));
        return vo;
    }

    @Override
    @Transactional
    public String submit(Long memberId, OrderSubmitDTO dto) {
        List<CartItemVO> items = cartItemService.getCheckedItems(memberId);
        if (items.isEmpty()) {
            throw new BusinessException("请选择商品");
        }

        // 乐观锁扣减库存
        for (CartItemVO item : items) {
            int rows = skuMapper.deductStock(item.getSkuId(), item.getQuantity());
            if (rows == 0) {
                throw new BusinessException("商品 [" + item.getProductName() + "] 库存不足");
            }
        }

        // 生成订单号
        String orderSn = orderSnGenerator.generate();

        // 计算金额
        BigDecimal totalAmount = items.stream()
            .map(i -> i.getProductPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal freightAmount = totalAmount.compareTo(new BigDecimal("99")) >= 0 ?
            BigDecimal.ZERO : new BigDecimal("10");
        BigDecimal payAmount = totalAmount.add(freightAmount);

        // 创建订单
        OmsOrder order = new OmsOrder();
        order.setOrderSn(orderSn);
        order.setMemberId(memberId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setFreightAmount(freightAmount);
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (dto.getCouponId() != null) {
            couponDiscount = couponService.calculateDiscount(memberId, dto.getCouponId(), totalAmount);
        }
        order.setCouponAmount(couponDiscount);
        order.setPayAmount(payAmount.subtract(couponDiscount));
        order.setPayType(0);
        order.setStatus(0);
        order.setNote(dto.getRemark());
        orderMapper.insert(order);

        // 标记优惠券已使用
        if (dto.getCouponId() != null && couponDiscount.compareTo(BigDecimal.ZERO) > 0) {
            couponService.useCoupon(memberId, dto.getCouponId(), order.getId());
        }

        // 创建订单明细
        for (CartItemVO item : items) {
            OmsOrderItem orderItem = new OmsOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderSn(orderSn);
            orderItem.setProductId(item.getProductId());
            orderItem.setProductSkuId(item.getSkuId());
            orderItem.setProductName(item.getProductName());
            orderItem.setProductPic(item.getProductPic());
            orderItem.setProductPrice(item.getProductPrice());
            orderItem.setProductQuantity(item.getQuantity());
            orderItem.setTotalPrice(item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderItemMapper.insert(orderItem);
        }

        // 清除已下单的购物车项
        List<Long> skuIds = items.stream().map(CartItemVO::getSkuId).toList();
        cartItemService.delete(memberId, skuIds);

        // 发送延迟消息（超时取消）
        try {
            rabbitTemplate.convertAndSend("order.delay.exchange", "order.cancel", orderSn,
                msg -> {
                    msg.getMessageProperties().setDelay(30 * 60 * 1000);
                    return msg;
                });
        } catch (Exception e) {
            log.warn("发送订单超时取消消息失败: {}", e.getMessage());
        }

        log.info("订单创建成功: orderSn={}, memberId={}, items={}", orderSn, memberId, items.size());
        return orderSn;
    }

    @Override
    @Transactional
    public void cancelOrder(String orderSn, String reason) {
        OmsOrder order = getByOrderSn(orderSn);
        if (order == null || order.getStatus() != 0) {
            return;
        }
        order.setStatus(4);
        orderMapper.updateById(order);
        // 恢复库存
        List<OmsOrderItem> items = orderItemMapper.selectByOrderId(order.getId());
        for (OmsOrderItem item : items) {
            skuMapper.addStock(item.getProductSkuId(), item.getProductQuantity());
        }
        log.info("订单已取消: orderSn={}, reason={}", orderSn, reason);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        OmsOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        orderStateMachine.checkTransition(order.getStatus(), status);
        order.setStatus(status);
        orderMapper.updateById(order);
    }

    @Override
    public PageResult<OmsOrder> list(Long memberId, int pageNum, int pageSize, Integer status) {
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getMemberId, memberId)
               .eq(status != null, OmsOrder::getStatus, status)
               .orderByDesc(OmsOrder::getCreateTime);
        Page<OmsOrder> page = orderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    @Override
    public OmsOrder getByOrderSn(String orderSn) {
        return orderMapper.selectOne(
            new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getOrderSn, orderSn)
        );
    }

    @Override
    public OmsOrder getById(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public List<OmsOrderItem> listOrderItems(Long orderId) {
        return orderItemMapper.selectByOrderId(orderId);
    }
}
