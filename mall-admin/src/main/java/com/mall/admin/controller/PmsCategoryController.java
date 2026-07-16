package com.mall.admin.controller;

import com.mall.common.result.Result;
import com.mall.model.entity.PmsCategory;
import com.mall.service.PmsCategoryService;
import com.mall.service.vo.PmsCategoryTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class PmsCategoryController {

    private final PmsCategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<PmsCategoryTreeVO>> tree() {
        return Result.success(categoryService.getTreeList());
    }

    @PostMapping
    public Result<Void> create(@RequestBody PmsCategory category) {
        categoryService.createCategory(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PmsCategory category) {
        categoryService.updateCategory(id, category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
