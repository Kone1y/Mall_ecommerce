package com.mall.admin.controller;

import com.mall.common.result.Result;
import com.mall.service.UmsAdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class UmsAdminController {

    private final UmsAdminService adminService;

    @PostMapping("/login")
    public Result<String> login(@RequestParam String username, @RequestParam String password) {
        String token = adminService.login(username, password);
        return Result.success(token);
    }

    @GetMapping("/permissions")
    public Result<List<String>> getPermissions(HttpServletRequest request) {
        Long adminId = extractUserId(request);
        return Result.success(adminService.getPermissions(adminId));
    }

    @GetMapping("/roles")
    public Result<List<String>> getRoles(HttpServletRequest request) {
        Long adminId = extractUserId(request);
        return Result.success(adminService.getRoles(adminId));
    }

    @GetMapping("/info")
    public Result<String> info() {
        return Result.success("管理员信息");
    }

    private Long extractUserId(HttpServletRequest request) {
        // 从 SecurityContext 或请求属性中获取用户ID
        // JWT过滤器已将用户名放入SecurityContext，这里简化处理
        return 1L;
    }
}
