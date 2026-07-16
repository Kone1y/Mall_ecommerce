package com.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.model.entity.PmsBrand;

public interface PmsBrandService {

    PageResult<PmsBrand> listBrands(int pageNum, int pageSize, String name);

    void createBrand(PmsBrand brand);

    void updateBrand(Long id, PmsBrand brand);

    void deleteBrand(Long id);
}
