package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ums_admin_role")
public class UmsAdminRole {
    private Long adminId;
    private Long roleId;
}
