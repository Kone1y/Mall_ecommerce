package com.mall.service;

import com.mall.model.entity.OmsOrder;
import com.mall.model.entity.OmsOrderItem;
import com.mall.common.result.PageResult;
import com.mall.service.dto.OrderSubmitDTO;
import com.mall.service.vo.OrderConfirmVO;

import java.util.List;

public interface OmsOrderService {

    OrderConfirmVO confirm(Long memberId);

    String submit(Long memberId, OrderSubmitDTO dto);

    void cancelOrder(String orderSn, String reason);

    void updateStatus(Long id, Integer status);

    PageResult<OmsOrder> list(Long memberId, int pageNum, int pageSize, Integer status);

    OmsOrder getByOrderSn(String orderSn);

    OmsOrder getById(Long id);

    List<OmsOrderItem> listOrderItems(Long orderId);
}
