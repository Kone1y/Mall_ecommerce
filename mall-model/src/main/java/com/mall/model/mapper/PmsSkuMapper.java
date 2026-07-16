package com.mall.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.model.entity.PmsSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PmsSkuMapper extends BaseMapper<PmsSku> {

    @Update("UPDATE pms_sku SET stock = stock - #{quantity} WHERE id = #{skuId} AND stock >= #{quantity}")
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    @Update("UPDATE pms_sku SET stock = stock + #{quantity} WHERE id = #{skuId}")
    int addStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);
}
