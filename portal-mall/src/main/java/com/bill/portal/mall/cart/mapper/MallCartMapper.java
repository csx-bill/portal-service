package com.bill.portal.mall.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bill.portal.mall.cart.entity.MallCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MallCartMapper extends BaseMapper<MallCart> {

    /**
     * 下单成功后物理删除购物车行（购物车不保留历史数据）
     */
    @Delete("<script>delete from mall_cart where user_id = #{userId} and id in "
            + "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>"
            + "</script>")
    int deletePhysically(@Param("userId") Long userId, @Param("ids") List<Long> ids);
}