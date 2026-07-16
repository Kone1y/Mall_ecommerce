package com.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.mall.service.OmsCartItemService;
import com.mall.service.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OmsCartItemServiceImpl implements OmsCartItemService {

    private final StringRedisTemplate stringRedisTemplate;
    private static final String CART_PREFIX = "cart:";

    private String cartKey(Long memberId) {
        return CART_PREFIX + memberId;
    }

    private String getCartItem(String key, String field) {
        Object val = stringRedisTemplate.opsForHash().get(key, field);
        return val != null ? val.toString() : null;
    }

    @Override
    public void add(Long memberId, CartItemVO item) {
        String key = cartKey(memberId);
        String field = item.getSkuId().toString();
        String existing = getCartItem(key, field);
        if (existing != null) {
            CartItemVO existingItem = JSON.parseObject(existing, CartItemVO.class);
            existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
            stringRedisTemplate.opsForHash().put(key, field, JSON.toJSONString(existingItem));
        } else {
            stringRedisTemplate.opsForHash().put(key, field, JSON.toJSONString(item));
        }
    }

    @Override
    public List<CartItemVO> list(Long memberId) {
        String key = cartKey(memberId);
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
        return entries.values().stream()
            .map(v -> JSON.parseObject(v.toString(), CartItemVO.class))
            .toList();
    }

    @Override
    public void updateQuantity(Long memberId, Long skuId, Integer quantity) {
        String key = cartKey(memberId);
        String field = skuId.toString();
        String existing = getCartItem(key, field);
        if (existing != null) {
            CartItemVO item = JSON.parseObject(existing, CartItemVO.class);
            item.setQuantity(quantity);
            stringRedisTemplate.opsForHash().put(key, field, JSON.toJSONString(item));
        }
    }

    @Override
    public void toggleCheck(Long memberId, Long skuId) {
        String key = cartKey(memberId);
        String field = skuId.toString();
        String existing = getCartItem(key, field);
        if (existing != null) {
            CartItemVO item = JSON.parseObject(existing, CartItemVO.class);
            item.setChecked(!item.getChecked());
            stringRedisTemplate.opsForHash().put(key, field, JSON.toJSONString(item));
        }
    }

    @Override
    public void delete(Long memberId, List<Long> skuIds) {
        String key = cartKey(memberId);
        String[] fields = skuIds.stream().map(String::valueOf).toArray(String[]::new);
        stringRedisTemplate.opsForHash().delete(key, fields);
    }

    @Override
    public void clearChecked(Long memberId) {
        String key = cartKey(memberId);
        List<CartItemVO> items = list(memberId);
        for (CartItemVO item : items) {
            if (Boolean.TRUE.equals(item.getChecked())) {
                stringRedisTemplate.opsForHash().delete(key, item.getSkuId().toString());
            }
        }
    }

    @Override
    public List<CartItemVO> getCheckedItems(Long memberId) {
        String key = cartKey(memberId);
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
        return entries.values().stream()
            .map(v -> JSON.parseObject(v.toString(), CartItemVO.class))
            .filter(item -> Boolean.TRUE.equals(item.getChecked()))
            .toList();
    }

    @Override
    public int getCount(Long memberId) {
        String key = cartKey(memberId);
        Long size = stringRedisTemplate.opsForHash().size(key);
        return size != null ? size.intValue() : 0;
    }

    @Override
    public void merge(Long memberId, List<CartItemVO> anonymousItems) {
        for (CartItemVO item : anonymousItems) {
            add(memberId, item);
        }
    }
}
