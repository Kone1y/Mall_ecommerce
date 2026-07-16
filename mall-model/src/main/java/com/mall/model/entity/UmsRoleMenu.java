package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ums_role_menu")
public class UmsRoleMenu {
    private Long roleId;
    private Long menuId;
}
