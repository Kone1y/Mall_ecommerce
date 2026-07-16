package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.common.util.JwtTokenUtil;
import com.mall.model.entity.UmsAdmin;
import com.mall.model.mapper.UmsAdminMapper;
import com.mall.service.UmsAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UmsAdminServiceImpl implements UmsAdminService {

    private final UmsAdminMapper adminMapper;
    private final JwtTokenUtil jwtTokenUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String login(String username, String password) {
        UmsAdmin admin = adminMapper.selectOne(
            new LambdaQueryWrapper<UmsAdmin>().eq(UmsAdmin::getUsername, username)
        );
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (admin.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "admin");
        claims.put("userId", admin.getId());
        String token = jwtTokenUtil.generateToken(admin.getUsername(), claims);
        stringRedisTemplate.opsForValue().set(
            "token:admin:" + admin.getId(), token, 24, TimeUnit.HOURS
        );
        return token;
    }

    @Override
    public List<String> getPermissions(Long adminId) {
        return adminMapper.selectPermissionsByAdminId(adminId);
    }

    @Override
    public List<String> getRoles(Long adminId) {
        return adminMapper.selectRoleCodesByAdminId(adminId);
    }
}
