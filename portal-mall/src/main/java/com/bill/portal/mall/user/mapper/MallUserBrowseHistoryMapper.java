package com.bill.portal.mall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bill.portal.mall.user.entity.MallUserBrowseHistory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MallUserBrowseHistoryMapper extends BaseMapper<MallUserBrowseHistory> {

    @Delete("DELETE FROM mall_user_browse_history WHERE user_id = #{userId} AND product_id = #{productId}")
    int deletePhysical(@Param("userId") Long userId, @Param("productId") Long productId);

    @Delete("DELETE FROM mall_user_browse_history WHERE user_id = #{userId}")
    int deleteAllByUser(@Param("userId") Long userId);
}
