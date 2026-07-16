package com.mall.service;

import com.mall.model.entity.PmsAttribute;

import java.util.List;

public interface PmsAttributeService {

    List<PmsAttribute> listByCategory(Long categoryId, Integer type);

    void createAttribute(PmsAttribute attribute);

    void updateAttribute(Long id, PmsAttribute attribute);

    void deleteAttribute(Long id);
}
