package com.mall.service.util;

import com.mall.common.constant.RedisKeyConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class OrderSnGenerator {

    private final StringRedisTemplate stringRedisTemplate;

    public String generate() {
        String key = RedisKeyConstant.ORDER_SN_PREFIX + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Long seq = stringRedisTemplate.opsForValue().increment(key);
        stringRedisTemplate.expire(key, 1, TimeUnit.DAYS);
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%06d", seq);
    }
}
