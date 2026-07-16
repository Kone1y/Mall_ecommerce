package com.mall.admin.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.PmsBrand;
import com.mall.service.PmsBrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/brand")
@RequiredArgsConstructor
public class PmsBrandController {

    private final PmsBrandService brandService;

    @GetMapping("/list")
    public Result<PageResult<PmsBrand>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        return Result.success(brandService.listBrands(pageNum, pageSize, name));
    }

    @GetMapping("/{id}")
    public Result<PmsBrand> getById(@PathVariable Long id) {
        return Result.success(brandService.listBrands(1, 10, null).getList().stream()
                .filter(b -> b.getId().equals(id)).findFirst().orElse(null));
    }

    @PostMapping
    public Result<Void> create(@RequestBody PmsBrand brand) {
        brandService.createBrand(brand);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PmsBrand brand) {
        brandService.updateBrand(id, brand);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        brandService.deleteBrand(id);
        return Result.success();
    }
}
