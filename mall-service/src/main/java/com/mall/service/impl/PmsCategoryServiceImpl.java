package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.model.entity.PmsCategory;
import com.mall.model.entity.PmsSpu;
import com.mall.model.mapper.PmsCategoryMapper;
import com.mall.model.mapper.PmsSpuMapper;
import com.mall.service.PmsCategoryService;
import com.mall.service.vo.PmsCategoryTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PmsCategoryServiceImpl implements PmsCategoryService {

    private final PmsCategoryMapper categoryMapper;
    private final PmsSpuMapper spuMapper;

    @Override
    public List<PmsCategoryTreeVO> getTreeList() {
        List<PmsCategory> all = categoryMapper.selectList(null);
        Map<Long, List<PmsCategory>> childrenMap = all.stream()
            .filter(c -> c.getParentId() != 0)
            .collect(Collectors.groupingBy(PmsCategory::getParentId));
        return all.stream()
            .filter(c -> c.getParentId() == 0)
            .map(c -> buildTreeNode(c, childrenMap))
            .sorted(Comparator.comparingInt(PmsCategoryTreeVO::getSort))
            .toList();
    }

    private PmsCategoryTreeVO buildTreeNode(PmsCategory category, Map<Long, List<PmsCategory>> childrenMap) {
        PmsCategoryTreeVO node = new PmsCategoryTreeVO(category);
        List<PmsCategory> children = childrenMap.getOrDefault(category.getId(), Collections.emptyList());
        node.setChildren(children.stream()
            .map(c -> buildTreeNode(c, childrenMap))
            .sorted(Comparator.comparingInt(PmsCategoryTreeVO::getSort))
            .toList());
        return node;
    }

    @Override
    public void createCategory(PmsCategory category) {
        categoryMapper.insert(category);
    }

    @Override
    public void updateCategory(Long id, PmsCategory category) {
        category.setId(id);
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        // 检查是否有子分类
        Long childCount = categoryMapper.selectCount(
            new LambdaQueryWrapper<PmsCategory>().eq(PmsCategory::getParentId, id)
        );
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        // 检查是否有关联商品
        Long productCount = spuMapper.selectCount(
            new LambdaQueryWrapper<PmsSpu>().eq(PmsSpu::getCategoryId, id)
        );
        if (productCount > 0) {
            throw new BusinessException("该分类下有商品，无法删除");
        }
        categoryMapper.deleteById(id);
    }
}
