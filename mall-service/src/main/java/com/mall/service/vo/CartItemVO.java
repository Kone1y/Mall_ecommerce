package com.mall.service.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemVO {

    private Long productId;
    private Long skuId;
    private String productName;
    private String productPic;
    private String productSubTitle;
    private BigDecimal productPrice;
    private Integer quantity;
    private Boolean checked;

    public BigDecimal getTotalPrice() {
        if (productPrice == null || quantity == null) return BigDecimal.ZERO;
        return productPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
