package com.mall.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.model.entity.UmsAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UmsAdminMapper extends BaseMapper<UmsAdmin> {

    @Select("""
        SELECT DISTINCT m.permission
        FROM ums_menu m
        INNER JOIN ums_role_menu rm ON m.id = rm.menu_id
        INNER JOIN ums_admin_role ar ON rm.role_id = ar.role_id
        WHERE ar.admin_id = #{adminId}
          AND m.status = 1
          AND m.permission != ''
        """)
    List<String> selectPermissionsByAdminId(@Param("adminId") Long adminId);

    @Select("""
        SELECT DISTINCT r.code
        FROM ums_role r
        INNER JOIN ums_admin_role ar ON r.id = ar.role_id
        WHERE ar.admin_id = #{adminId}
          AND r.status = 1
        """)
    List<String> selectRoleCodesByAdminId(@Param("adminId") Long adminId);
}
