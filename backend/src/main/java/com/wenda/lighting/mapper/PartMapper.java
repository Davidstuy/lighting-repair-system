package com.wenda.lighting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wenda.lighting.entity.Part;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface PartMapper extends BaseMapper<Part> {

    @Update("UPDATE part SET stock = stock - #{qty} WHERE id = #{partId} AND stock >= #{qty} AND deleted = 0")
    int deductStock(@Param("partId") Long partId, @Param("qty") int qty);

    @Update("UPDATE part SET stock = stock + #{qty} WHERE id = #{partId} AND deleted = 0")
    int addStock(@Param("partId") Long partId, @Param("qty") int qty);

    @Update("UPDATE part SET stock = #{stock} WHERE id = #{partId} AND deleted = 0")
    int setStock(@Param("partId") Long partId, @Param("stock") int stock);
}
