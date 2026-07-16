package com.mall.service;

import com.mall.common.result.PageResult;
import com.mall.model.entity.PmsCategory;
import com.mall.service.vo.PmsCategoryTreeVO;

import java.util.List;

public interface PmsCategoryService {

    List<PmsCategoryTreeVO> getTreeList();

    void createCategory(PmsCategory category);

    void updateCategory(Long id, PmsCategory category);

    void deleteCategory(Long id);
}
