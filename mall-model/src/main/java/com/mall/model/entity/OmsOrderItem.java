package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("oms_order_item")
public class OmsOrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderSn;
    private Long productId;
    private String productName;
    private String productPic;
    private Long productSkuId;
    private BigDecimal productPrice;
    private Integer productQuantity;
    private BigDecimal totalPrice;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
