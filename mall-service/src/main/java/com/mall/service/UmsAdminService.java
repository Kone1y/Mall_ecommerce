package com.mall.service;

import java.util.List;

public interface UmsAdminService {

    String login(String username, String password);

    List<String> getPermissions(Long adminId);

    List<String> getRoles(Long adminId);
}
