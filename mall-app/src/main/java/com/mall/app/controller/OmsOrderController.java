package com.mall.app.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.OmsOrder;
import com.mall.model.entity.OmsOrderItem;
import com.mall.service.OmsOrderService;
import com.mall.service.dto.OrderSubmitDTO;
import com.mall.service.vo.OrderConfirmVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OmsOrderController {

    private final OmsOrderService orderService;

    @GetMapping("/confirm")
    public Result<OrderConfirmVO> confirm() {
        Long memberId = 1L;
        return Result.success(orderService.confirm(memberId));
    }

    @PostMapping("/submit")
    public Result<String> submit(@RequestBody OrderSubmitDTO dto) {
        Long memberId = 1L;
        return Result.success(orderService.submit(memberId, dto));
    }

    @GetMapping("/list")
    public Result<PageResult<OmsOrder>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        Long memberId = 1L;
        return Result.success(orderService.list(memberId, pageNum, pageSize, status));
    }

    @GetMapping("/detail/{id}")
    public Result<OmsOrder> detail(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @GetMapping("/items/{orderId}")
    public Result<List<OmsOrderItem>> items(@PathVariable Long orderId) {
        return Result.success(orderService.listOrderItems(orderId));
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        orderService.updateStatus(id, status);
        return Result.success();
    }

    @PostMapping("/cancel/{orderSn}")
    public Result<Void> cancel(@PathVariable String orderSn) {
        orderService.cancelOrder(orderSn, "用户主动取消");
        return Result.success();
    }
}
