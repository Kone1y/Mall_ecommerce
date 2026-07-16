package com.mall.admin.controller;

import com.mall.common.result.Result;
import com.mall.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchAdminController {

    private final ProductSearchService productSearchService;

    @PostMapping("/sync")
    public Result<Void> syncAll() {
        productSearchService.syncAll();
        return Result.success();
    }
}
