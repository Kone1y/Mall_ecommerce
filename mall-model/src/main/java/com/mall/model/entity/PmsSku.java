package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_sku")
public class PmsSku {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long spuId;
    private String name;
    private String specs;
    private BigDecimal price;
    private Integer stock;
    private String pic;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
