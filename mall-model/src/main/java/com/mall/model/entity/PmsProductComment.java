package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pms_product_comment")
public class PmsProductComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long memberId;
    private Long orderId;
    private String content;
    private Integer star;
    private String pics;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
