package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.model.entity.PmsBrand;
import com.mall.model.mapper.PmsBrandMapper;
import com.mall.service.PmsBrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PmsBrandServiceImpl implements PmsBrandService {

    private final PmsBrandMapper brandMapper;

    @Override
    public PageResult<PmsBrand> listBrands(int pageNum, int pageSize, String name) {
        LambdaQueryWrapper<PmsBrand> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), PmsBrand::getName, name)
               .orderByDesc(PmsBrand::getSort);
        Page<PmsBrand> page = brandMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    @Override
    public void createBrand(PmsBrand brand) {
        brandMapper.insert(brand);
    }

    @Override
    public void updateBrand(Long id, PmsBrand brand) {
        brand.setId(id);
        brandMapper.updateById(brand);
    }

    @Override
    public void deleteBrand(Long id) {
        brandMapper.deleteById(id);
    }
}
