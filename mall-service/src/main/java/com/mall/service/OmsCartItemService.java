package com.mall.service;

import com.mall.service.vo.CartItemVO;

import java.util.List;

public interface OmsCartItemService {

    void add(Long memberId, CartItemVO item);

    List<CartItemVO> list(Long memberId);

    void updateQuantity(Long memberId, Long skuId, Integer quantity);

    void toggleCheck(Long memberId, Long skuId);

    void delete(Long memberId, List<Long> skuIds);

    void clearChecked(Long memberId);

    int getCount(Long memberId);

    List<CartItemVO> getCheckedItems(Long memberId);

    void merge(Long memberId, List<CartItemVO> anonymousItems);
}
