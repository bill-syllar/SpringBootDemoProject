package com.lzj.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzj.admin.pojo.Goods;
import com.lzj.admin.pojo.GoodsType;
import com.lzj.admin.mapper.GoodsMapper;
import com.lzj.admin.query.GoodsQuery;
import com.lzj.admin.service.CustomerReturnListGoodsService;
import com.lzj.admin.service.GoodsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lzj.admin.service.GoodsTypeService;
import com.lzj.admin.service.SaleListGoodsService;
import com.lzj.admin.utils.AssertUtil;
import com.lzj.admin.utils.PageResultUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品表实现类
 * 
 * @author TianTian
 * @date 2022/1/19 14:51
 */
@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

	@Autowired
	private GoodsTypeService goodsTypeService;

	@Override
	public Map<String, Object> queryGoodsList(GoodsQuery goodsQuery) {
		QueryWrapper<Goods> wrapper = new QueryWrapper<>();
	    if (StringUtils.isNotBlank(goodsQuery.getGoodsName())) {
	        wrapper.like("name", goodsQuery.getGoodsName());
	    }
	    if (goodsQuery.getTypeId() != null && goodsQuery.getTypeId() > 0) {
	        wrapper.eq("type_id", goodsQuery.getTypeId());
	    }
	    wrapper.eq("is_del", 0);
	    wrapper.orderByDesc("id");

	    Page<Goods> page = new Page<>(goodsQuery.getPage(), goodsQuery.getLimit());
	    IPage<Goods> iPage = this.page(page, wrapper);

	    List<Goods> records = iPage.getRecords();
	    for (Goods goods : records) {
	        // 填充类别名称
	        if (goods.getTypeId() != null) {
	            GoodsType goodsType = goodsTypeService.getById(goods.getTypeId());
	            if (goodsType != null) {
	                goods.setTypeName(goodsType.getName());
	            }
	        }
	        // 填充单位名称（UNIT 存的是字符串，直接赋值）
	        if (StringUtils.isNotBlank(goods.getUnit())) {
	            goods.setUnitName(goods.getUnit());
	        }
	    }

	    Map<String, Object> result = new HashMap<>();
	    result.put("code", 0);
	    result.put("msg", "");
	    result.put("count", iPage.getTotal());
	    result.put("data", records);
	    return result;
	}

}
