package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.common.util.JwtTokenUtil;
import com.mall.model.entity.UmsMember;
import com.mall.model.mapper.UmsMemberMapper;
import com.mall.service.UmsMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UmsMemberServiceImpl implements UmsMemberService {

    private final UmsMemberMapper memberMapper;
    private final JwtTokenUtil jwtTokenUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void register(String username, String password, String phone) {
        Long count = memberMapper.selectCount(
            new LambdaQueryWrapper<UmsMember>().eq(UmsMember::getUsername, username)
        );
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        if (phone != null && !phone.isEmpty()) {
            count = memberMapper.selectCount(
                new LambdaQueryWrapper<UmsMember>().eq(UmsMember::getPhone, phone)
            );
            if (count > 0) {
                throw new BusinessException("手机号已注册");
            }
        }
        UmsMember member = new UmsMember();
        member.setUsername(username);
        member.setPassword(passwordEncoder.encode(password));
        member.setPhone(phone);
        member.setNickname(username);
        member.setStatus(1);
        memberMapper.insert(member);
    }

    @Override
    public UmsMember getByUsername(String username) {
        return memberMapper.selectOne(
            new LambdaQueryWrapper<UmsMember>().eq(UmsMember::getUsername, username)
        );
    }

    @Override
    public String login(String username, String password) {
        UmsMember member = getByUsername(username);
        if (member == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(password, member.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (member.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "member");
        claims.put("userId", member.getId());
        String token = jwtTokenUtil.generateToken(member.getUsername(), claims);
        stringRedisTemplate.opsForValue().set(
            "token:member:" + member.getId(), token, 24, TimeUnit.HOURS
        );
        return token;
    }
}
