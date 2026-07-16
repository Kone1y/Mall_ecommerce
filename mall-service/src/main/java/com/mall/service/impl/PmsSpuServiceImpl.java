package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.model.entity.PmsSku;
import com.mall.model.entity.PmsSpu;
import com.mall.model.mapper.PmsSkuMapper;
import com.mall.model.mapper.PmsSpuMapper;
import com.mall.service.PmsSpuService;
import com.mall.service.dto.SkuDTO;
import com.mall.service.dto.SpuSaveDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PmsSpuServiceImpl implements PmsSpuService {

    private final PmsSpuMapper spuMapper;
    private final PmsSkuMapper skuMapper;
    private final com.mall.service.ProductSearchService productSearchService;

    @Override
    public PageResult<PmsSpu> list(int pageNum, int pageSize, String name, Long brandId, Long categoryId, Integer publishStatus) {
        LambdaQueryWrapper<PmsSpu> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), PmsSpu::getName, name)
               .eq(brandId != null, PmsSpu::getBrandId, brandId)
               .eq(categoryId != null, PmsSpu::getCategoryId, categoryId)
               .eq(publishStatus != null, PmsSpu::getPublishStatus, publishStatus)
               .orderByDesc(PmsSpu::getCreateTime);
        Page<PmsSpu> page = spuMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    @Override
    @Transactional
    public void create(SpuSaveDTO dto) {
        // 1. 插入 SPU
        PmsSpu spu = new PmsSpu();
        spu.setName(dto.getName());
        spu.setBrandId(dto.getBrandId());
        spu.setCategoryId(dto.getCategoryId());
        spu.setPic(dto.getPic());
        spu.setAlbum(dto.getAlbum());
        spu.setDescription(dto.getDescription());
        spu.setDetail(dto.getDetail());
        spu.setPrice(dto.getPrice());
        spu.setPublishStatus(0);
        spuMapper.insert(spu);

        // 2. 批量插入 SKU
        for (SkuDTO skuDTO : dto.getSkuList()) {
            PmsSku sku = new PmsSku();
            sku.setSpuId(spu.getId());
            sku.setName(skuDTO.getName());
            sku.setSpecs(skuDTO.getSpecs());
            sku.setPrice(skuDTO.getPrice());
            sku.setStock(skuDTO.getStock());
            sku.setPic(skuDTO.getPic());
            sku.setStatus(1);
            skuMapper.insert(sku);
        }
    }

    @Override
    public void updatePublishStatus(Long id, Integer status) {
        PmsSpu spu = new PmsSpu();
        spu.setId(id);
        spu.setPublishStatus(status);
        spuMapper.updateById(spu);
        if (status == 1) {
            productSearchService.addToIndex(id);
        } else {
            productSearchService.removeFromIndex(id);
        }
    }

    @Override
    public void deleteSpu(Long id) {
        spuMapper.deleteById(id);
        skuMapper.delete(new LambdaQueryWrapper<PmsSku>().eq(PmsSku::getSpuId, id));
        productSearchService.removeFromIndex(id);
    }

    @Override
    public List<PmsSku> listSkusBySpuId(Long spuId) {
        return skuMapper.selectList(
            new LambdaQueryWrapper<PmsSku>().eq(PmsSku::getSpuId, spuId)
        );
    }

    @Override
    public PmsSpu getById(Long id) {
        return spuMapper.selectById(id);
    }
}
