package com.mall.service;

import java.util.List;

public interface SeckillService {

    void preload();

    String execute(Long memberId, Long productId);

    List<com.mall.model.entity.PmsSeckillProduct> listActive();
}
