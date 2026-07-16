package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_spu")
public class PmsSpu {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long brandId;
    private Long categoryId;
    private String pic;
    private String album;
    private String description;
    private String detail;
    private BigDecimal price;
    private Integer publishStatus;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
