package com.mall.admin.controller;

import com.mall.common.result.Result;
import com.mall.model.entity.PmsAttribute;
import com.mall.service.PmsAttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/attribute")
@RequiredArgsConstructor
public class PmsAttributeController {

    private final PmsAttributeService attributeService;

    @GetMapping("/list")
    public Result<List<PmsAttribute>> list(
            @RequestParam Long categoryId,
            @RequestParam(required = false, defaultValue = "0") Integer type) {
        return Result.success(attributeService.listByCategory(categoryId, type));
    }

    @PostMapping
    public Result<Void> create(@RequestBody PmsAttribute attribute) {
        attributeService.createAttribute(attribute);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PmsAttribute attribute) {
        attributeService.updateAttribute(id, attribute);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        attributeService.deleteAttribute(id);
        return Result.success();
    }
}
