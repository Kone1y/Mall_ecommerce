package com.mall.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.model.entity.OmsOrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OmsOrderItemMapper extends BaseMapper<OmsOrderItem> {

    @Select("SELECT * FROM oms_order_item WHERE order_id = #{orderId}")
    List<OmsOrderItem> selectByOrderId(@Param("orderId") Long orderId);
}
