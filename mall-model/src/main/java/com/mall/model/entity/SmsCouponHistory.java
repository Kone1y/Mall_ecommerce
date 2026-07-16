package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sms_coupon_history")
public class SmsCouponHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long couponId;
    private Long memberId;
    private Long orderId;
    private LocalDateTime useTime;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime getTime;
}
