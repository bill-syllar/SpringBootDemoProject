package com.lzj.admin.service;

import com.lzj.admin.pojo.Goods;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lzj.admin.query.GoodsQuery;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

/**
 * 商品表服务
 * 
 * @author TianTian
 * @date 2022/1/19 13:55
 */
public interface GoodsService extends IService<Goods> {

	public Map<String, Object> queryGoodsList(GoodsQuery goodsQuery);

	Map<String, Object> stockList(GoodsQuery goodsQuery);

	void saveGoods(Goods goods);

	void deleteGoods(Integer id);

	Map<String, Object> listAlarm(GoodsQuery goodsQuery);

	Map<String, Object> listByInventoryZero(GoodsQuery goodsQuery);

	Map<String, Object> listByInventoryHas(GoodsQuery goodsQuery);
}
