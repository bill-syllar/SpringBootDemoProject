package com.lzj.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzj.admin.pojo.Goods;
import com.lzj.admin.pojo.GoodsType;
import com.lzj.admin.pojo.GoodsUnit;
import com.lzj.admin.mapper.GoodsMapper;
import com.lzj.admin.query.GoodsQuery;
import com.lzj.admin.service.CustomerReturnListGoodsService;
import com.lzj.admin.service.GoodsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lzj.admin.service.GoodsTypeService;
import com.lzj.admin.service.GoodsUnitService;
import com.lzj.admin.service.SaleListGoodsService;
import com.lzj.admin.utils.AssertUtil;
import com.lzj.admin.utils.PageResultUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import java.util.ArrayList;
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
	@Resource
	private GoodsMapper goodsMapper;
	@Resource
	private GoodsUnitService goodsUnitService;

	@Override
	public Map<String, Object> queryGoodsList(GoodsQuery goodsQuery) {
		QueryWrapper<Goods> wrapper = new QueryWrapper<>();
		if (StringUtils.isNotBlank(goodsQuery.getGoodsName())) {
			wrapper.like("name", goodsQuery.getGoodsName());
		}

		// 处理类别筛选
		Integer typeId = goodsQuery.getTypeId();
		if (typeId != null && typeId > 0) {
			// 查询当前节点信息
			GoodsType currentType = goodsTypeService.getById(typeId);
			if (currentType != null) {
				if (currentType.getState() == 1) { // 父节点
					// 查询所有子节点（包括自身）
					List<GoodsType> allTypes = goodsTypeService.list();
					List<Integer> typeIds = new ArrayList<>();
					typeIds.add(typeId); // 包含自身（虽然自身不会有商品）
					collectChildIds(allTypes, typeId, typeIds);
					wrapper.in("type_id", typeIds);
				} else { // 叶子节点
					wrapper.eq("type_id", typeId);
				}
			}
		}
		// 如果 typeId 为 1，则不加任何类别条件，显示全部商品

		wrapper.eq("is_del", 0);
		wrapper.orderByDesc("id");

		Page<Goods> page = new Page<>(goodsQuery.getPage(), goodsQuery.getLimit());
		IPage<Goods> iPage = this.page(page, wrapper);

		// 填充类别名称和单位名称（与原代码相同）
		List<Goods> records = iPage.getRecords();
		for (Goods goods : records) {
			if (goods.getTypeId() != null) {
				GoodsType goodsType = goodsTypeService.getById(goods.getTypeId());
				if (goodsType != null) {
					goods.setTypeName(goodsType.getName());
				}
			}
			if (StringUtils.isNotBlank(goods.getUnit())) {
				// 需要注入 GoodsUnitService 并在循环外查询所有单位做缓存
				GoodsUnit unit = goodsUnitService.getById(Integer.parseInt(goods.getUnit()));
				goods.setUnitName(unit != null ? unit.getName() : "");
			}
		}

		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("count", iPage.getTotal());
		result.put("data", records);
		return result;
	}

	/**
	 * 递归收集所有子节点ID
	 */
	private void collectChildIds(List<GoodsType> allTypes, Integer parentId, List<Integer> result) {
		for (GoodsType type : allTypes) {
			if (parentId.equals(type.getpId())) {
				result.add(type.getId());
				collectChildIds(allTypes, type.getId(), result); // 递归查找子节点
			}
		}
	}

	@Override
	public Map<String, Object> stockList(GoodsQuery goodsQuery) {
		// 1. 处理类别筛选（递归收集所有子节点）
		List<Integer> typeIds = null;
		Integer typeId = goodsQuery.getTypeId();
		if (typeId != null && typeId > 0) {
			typeIds = new ArrayList<>();
			GoodsType currentType = goodsTypeService.getById(typeId);
			if (currentType != null && currentType.getState() == 1) {
				// 父节点：找出所有后代叶子节点
				List<GoodsType> allTypes = goodsTypeService.list();
				collectChildIds(allTypes, typeId, typeIds);
			} else {
				typeIds.add(typeId);
			}
		}

		// 2. 分页查询
		Page<Goods> page = new Page<>(goodsQuery.getPage(), goodsQuery.getLimit());
		IPage<Goods> iPage = goodsMapper.queryStockList(page, goodsQuery.getGoodsName(), typeIds);

		// 3. 组装返回结果
		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("count", iPage.getTotal());
		result.put("data", iPage.getRecords());
		return result;
	}

	@Override
	public void saveGoods(Goods goods) {
		AssertUtil.isTrue(StringUtils.isBlank(goods.getName()), "商品名称不能为空");
		if (goods.getId() == null) {
			goods.setState(0);
			goods.setInventoryQuantity(0);
			goods.setIsDel(0);
			// 解决 last_purchasing_price 不能为 null 的问题
			if (goods.getLastPurchasingPrice() == null) {
				goods.setLastPurchasingPrice(goods.getPurchasingPrice());
			}
			// 自动生成商品编码
			if (StringUtils.isBlank(goods.getCode())) {
				String maxCode = this.baseMapper.getMaxCode(); // 需要在 GoodsMapper 里定义
				int nextCode = 1;
				if (StringUtils.isNotBlank(maxCode)) {
					nextCode = Integer.parseInt(maxCode) + 1;
				}
				goods.setCode(String.format("%04d", nextCode)); // 格式 0001, 0002 ...
			}
			this.save(goods);
		} else {
			// 编辑：先从数据库获取原记录，只更新可修改的字段
			Goods existing = this.getById(goods.getId());
			existing.setName(goods.getName());
			existing.setModel(goods.getModel());
			existing.setPurchasingPrice(goods.getPurchasingPrice());
			existing.setSellingPrice(goods.getSellingPrice());
			existing.setMinNum(goods.getMinNum());
			existing.setUnit(goods.getUnit());
			existing.setProducer(goods.getProducer());
			existing.setRemarks(goods.getRemarks());
			existing.setTypeId(goods.getTypeId());
			// 上次采购价：如果前端没传，保持原值
			if (goods.getLastPurchasingPrice() != null) {
				existing.setLastPurchasingPrice(goods.getLastPurchasingPrice());
			}
			this.updateById(existing);
		}
	}

	@Override
	public void deleteGoods(Integer id) {
		Goods goods = this.getById(id);
		AssertUtil.isTrue(goods == null, "该商品不存在");
		// 逻辑删除
		goods.setIsDel(1);
		this.updateById(goods);
	}

	@Override
	public Map<String, Object> listAlarm(GoodsQuery goodsQuery) {
		QueryWrapper<Goods> wrapper = new QueryWrapper<>();
		wrapper.eq("is_del", 0);
		// 库存报警：库存量 < 库存下限
		wrapper.apply("inventory_quantity < min_num");
		// 商品名模糊查询
		if (StringUtils.isNotBlank(goodsQuery.getGoodsName())) {
			wrapper.like("name", goodsQuery.getGoodsName());
		}
		wrapper.orderByAsc("id");

		Page<Goods> page = new Page<>(goodsQuery.getPage(), goodsQuery.getLimit());
		IPage<Goods> iPage = this.page(page, wrapper);

		List<Goods> records = iPage.getRecords();
		for (Goods goods : records) {
			if (goods.getTypeId() != null) {
				GoodsType gt = goodsTypeService.getById(goods.getTypeId());
				goods.setTypeName(gt != null ? gt.getName() : "");
			}
			if (StringUtils.isNotBlank(goods.getUnit())) {
				GoodsUnit unit = goodsUnitService.getById(Integer.parseInt(goods.getUnit()));
				goods.setUnitName(unit != null ? unit.getName() : "");
			}
		}

		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("count", iPage.getTotal());
		result.put("data", records);
		return result;
	}

	@Override
	public Map<String, Object> listByInventoryZero(GoodsQuery goodsQuery) {
		QueryWrapper<Goods> wrapper = new QueryWrapper<>();
		wrapper.eq("is_del", 0);
		wrapper.eq("inventory_quantity", 0); // 库存为 0
		if (StringUtils.isNotBlank(goodsQuery.getGoodsName())) {
			wrapper.like("name", goodsQuery.getGoodsName());
		}
		wrapper.orderByDesc("id");

		Page<Goods> page = new Page<>(goodsQuery.getPage(), goodsQuery.getLimit());
		IPage<Goods> iPage = this.page(page, wrapper);

		fillGoodsInfo(iPage.getRecords()); // 填充类别和单位名称
		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("count", iPage.getTotal());
		result.put("data", iPage.getRecords());
		return result;
	}

	@Override
	public Map<String, Object> listByInventoryHas(GoodsQuery goodsQuery) {
		QueryWrapper<Goods> wrapper = new QueryWrapper<>();
		wrapper.eq("is_del", 0);
		wrapper.gt("inventory_quantity", 0); // 库存大于 0
		if (StringUtils.isNotBlank(goodsQuery.getGoodsName())) {
			wrapper.like("name", goodsQuery.getGoodsName());
		}
		wrapper.orderByDesc("id");

		Page<Goods> page = new Page<>(goodsQuery.getPage(), goodsQuery.getLimit());
		IPage<Goods> iPage = this.page(page, wrapper);

		fillGoodsInfo(iPage.getRecords());
		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("count", iPage.getTotal());
		result.put("data", iPage.getRecords());
		return result;
	}

	/**
	 * 抽取出公共的填充逻辑，避免重复代码
	 * 
	 * @param records
	 */
	private void fillGoodsInfo(List<Goods> records) {
		for (Goods goods : records) {
			if (goods.getTypeId() != null) {
				GoodsType gt = goodsTypeService.getById(goods.getTypeId());
				goods.setTypeName(gt != null ? gt.getName() : "");
			}
			if (StringUtils.isNotBlank(goods.getUnit())) {
				GoodsUnit unit = goodsUnitService.getById(Integer.parseInt(goods.getUnit()));
				goods.setUnitName(unit != null ? unit.getName() : "");
			}
		}
	}
}
