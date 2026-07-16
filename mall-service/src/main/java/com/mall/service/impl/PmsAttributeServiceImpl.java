package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.model.entity.PmsAttribute;
import com.mall.model.mapper.PmsAttributeMapper;
import com.mall.service.PmsAttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PmsAttributeServiceImpl implements PmsAttributeService {

    private final PmsAttributeMapper attributeMapper;

    @Override
    public List<PmsAttribute> listByCategory(Long categoryId, Integer type) {
        LambdaQueryWrapper<PmsAttribute> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsAttribute::getCategoryId, categoryId)
               .eq(type != null, PmsAttribute::getType, type)
               .orderByAsc(PmsAttribute::getSort);
        return attributeMapper.selectList(wrapper);
    }

    @Override
    public void createAttribute(PmsAttribute attribute) {
        attributeMapper.insert(attribute);
    }

    @Override
    public void updateAttribute(Long id, PmsAttribute attribute) {
        attribute.setId(id);
        attributeMapper.updateById(attribute);
    }

    @Override
    public void deleteAttribute(Long id) {
        attributeMapper.deleteById(id);
    }
}
