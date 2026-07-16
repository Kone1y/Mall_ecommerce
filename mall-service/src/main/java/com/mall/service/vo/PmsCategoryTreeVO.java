package com.mall.service.vo;

import com.mall.model.entity.PmsCategory;
import lombok.Data;

import java.util.List;

@Data
public class PmsCategoryTreeVO {

    private Long id;
    private Long parentId;
    private String name;
    private Integer level;
    private Integer sort;
    private List<PmsCategoryTreeVO> children;

    public PmsCategoryTreeVO(PmsCategory category) {
        this.id = category.getId();
        this.parentId = category.getParentId();
        this.name = category.getName();
        this.level = category.getLevel();
        this.sort = category.getSort();
    }
}
