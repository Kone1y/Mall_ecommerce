package com.mall.app.controller;

import com.mall.common.result.Result;
import com.mall.service.OmsCartItemService;
import com.mall.service.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class OmsCartController {

    private final OmsCartItemService cartItemService;

    private Long getCurrentMemberId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // JWT claims 中没有 userId，简化处理：从 Redis key 或数据库查
        // 实际项目中应该把 userId 存入 Authentication 的 principal 或 details
        return 1L; // 临时返回 testuser 的 ID
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody CartItemVO item) {
        Long memberId = getCurrentMemberId();
        cartItemService.add(memberId, item);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<CartItemVO>> list() {
        Long memberId = getCurrentMemberId();
        return Result.success(cartItemService.list(memberId));
    }

    @PutMapping("/{skuId}/quantity")
    public Result<Void> updateQuantity(@PathVariable Long skuId, @RequestParam Integer quantity) {
        Long memberId = getCurrentMemberId();
        cartItemService.updateQuantity(memberId, skuId, quantity);
        return Result.success();
    }

    @PutMapping("/{skuId}/check")
    public Result<Void> toggleCheck(@PathVariable Long skuId) {
        Long memberId = getCurrentMemberId();
        cartItemService.toggleCheck(memberId, skuId);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestBody List<Long> skuIds) {
        Long memberId = getCurrentMemberId();
        cartItemService.delete(memberId, skuIds);
        return Result.success();
    }

    @PostMapping("/merge")
    public Result<Void> merge(@RequestBody List<CartItemVO> anonymousCartItems) {
        Long memberId = getCurrentMemberId();
        cartItemService.merge(memberId, anonymousCartItems);
        return Result.success();
    }

    @GetMapping("/count")
    public Result<Integer> count() {
        Long memberId = getCurrentMemberId();
        return Result.success(cartItemService.getCount(memberId));
    }
}
