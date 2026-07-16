package com.mall.app.controller;

import com.mall.common.result.Result;
import com.mall.model.document.ProductDocument;
import com.mall.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final ProductSearchService productSearchService;

    @GetMapping
    public Result<List<ProductDocument>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String sort) {
        return Result.success(
                productSearchService.search(keyword, pageNum, pageSize, brandId, categoryId, sort));
    }

    @GetMapping("/suggest")
    public Result<List<String>> suggest(@RequestParam String keyword) {
        return Result.success(productSearchService.getSuggestions(keyword));
    }

    @GetMapping("/hot-words")
    public Result<List<String>> hotWords(@RequestParam(defaultValue = "10") int count) {
        return Result.success(productSearchService.getHotWords(count));
    }
}
