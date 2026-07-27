package com.lzj.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzj.admin.pojo.Goods;
import com.lzj.admin.query.GoodsQuery;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface GoodsMapper extends BaseMapper<Goods> {

	IPage<Goods> queryStockList(Page<Goods> page,
            @Param("goodsName") String goodsName,
            @Param("typeIds") List<Integer> typeIds);
	
	@Select("SELECT MAX(code) FROM t_goods")
	String getMaxCode();
}
