package com.mall.service;

import com.mall.common.result.PageResult;
import com.mall.model.entity.PmsSku;
import com.mall.model.entity.PmsSpu;
import com.mall.service.dto.SkuDTO;
import com.mall.service.dto.SpuSaveDTO;

import java.util.List;

public interface PmsSpuService {

    PageResult<PmsSpu> list(int pageNum, int pageSize, String name, Long brandId, Long categoryId, Integer publishStatus);

    void create(SpuSaveDTO dto);

    void updatePublishStatus(Long id, Integer status);

    void deleteSpu(Long id);

    List<PmsSku> listSkusBySpuId(Long spuId);

    PmsSpu getById(Long id);
}
