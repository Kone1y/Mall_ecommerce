package com.mall.service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SpuSaveDTO {

    private String name;
    private Long brandId;
    private Long categoryId;
    private String pic;
    private String album;
    private String description;
    private String detail;
    private BigDecimal price;
    private List<SkuDTO> skuList;
}
