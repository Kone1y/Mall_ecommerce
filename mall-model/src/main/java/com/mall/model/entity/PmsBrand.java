package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pms_brand")
public class PmsBrand {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String logo;
    private String firstLetter;
    private Integer sort;
    private Integer showStatus;
    private Integer productCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
