package com.mall.admin.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.PmsSku;
import com.mall.model.entity.PmsSpu;
import com.mall.service.PmsSpuService;
import com.mall.service.dto.SpuSaveDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/spu")
@RequiredArgsConstructor
public class PmsSpuController {

    private final PmsSpuService spuService;

    @GetMapping("/list")
    public Result<PageResult<PmsSpu>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer publishStatus) {
        return Result.success(spuService.list(pageNum, pageSize, name, brandId, categoryId, publishStatus));
    }

    @GetMapping("/{id}")
    public Result<PmsSpu> getById(@PathVariable Long id) {
        return Result.success(spuService.getById(id));
    }

    @GetMapping("/{id}/skus")
    public Result<List<PmsSku>> listSkus(@PathVariable Long id) {
        return Result.success(spuService.listSkusBySpuId(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody SpuSaveDTO dto) {
        spuService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        spuService.updatePublishStatus(id, 1);
        return Result.success();
    }

    @PutMapping("/{id}/unpublish")
    public Result<Void> unpublish(@PathVariable Long id) {
        spuService.updatePublishStatus(id, 0);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        spuService.deleteSpu(id);
        return Result.success();
    }
}
