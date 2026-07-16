package com.mall.service.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SkuDTO {

    private String name;
    private String specs;  // JSON
    private BigDecimal price;
    private Integer stock;
    private String pic;
}
