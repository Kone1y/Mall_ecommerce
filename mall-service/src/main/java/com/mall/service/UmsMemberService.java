package com.mall.service;

import com.mall.model.entity.UmsMember;

public interface UmsMemberService {

    void register(String username, String password, String phone);

    UmsMember getByUsername(String username);

    String login(String username, String password);
}
