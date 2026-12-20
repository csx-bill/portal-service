package com.bill.portal.mall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bill.portal.mall.user.entity.MallUserFavorite;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MallUserFavoriteMapper extends BaseMapper<MallUserFavorite> {

    /** 收藏取消走物理删除，避免唯一键 (user_id, product_id) 与逻辑删除冲突 */
    @Delete("DELETE FROM mall_user_favorite WHERE user_id = #{userId} AND product_id = #{productId}")
    int deletePhysical(@Param("userId") Long userId, @Param("productId") Long productId);
}
