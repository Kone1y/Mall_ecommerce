package com.mall.app.controller;

import com.mall.common.result.Result;
import com.mall.service.UmsMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class UmsMemberController {

    private final UmsMemberService memberService;

    @PostMapping("/register")
    public Result<Void> register(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam(required = false) String phone) {
        memberService.register(username, password, phone);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<String> login(@RequestParam String username, @RequestParam String password) {
        String token = memberService.login(username, password);
        return Result.success(token);
    }

    @GetMapping("/info")
    public Result<String> info() {
        return Result.success("获取用户信息成功");
    }
}
