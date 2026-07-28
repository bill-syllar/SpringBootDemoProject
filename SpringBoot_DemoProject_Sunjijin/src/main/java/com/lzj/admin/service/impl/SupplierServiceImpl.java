package com.lzj.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lzj.admin.mapper.SupplierMapper;
import com.lzj.admin.pojo.Supplier;
import com.lzj.admin.query.SupplierQuery;
import com.lzj.admin.service.SupplierService;
import com.lzj.admin.utils.AssertUtil;
import com.lzj.admin.utils.PageResultUtil;
import com.lzj.admin.utils.StringUtil;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 供应商服务类
 * 
 * @author TianTian
 * @date 2022/1/19 14:43
 */
@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

	@Override
	public List<Supplier> listAvailableSuppliers() {
		// this.list() 是父类 ServiceImpl 提供的方法，会自动调用 BaseMapper 的 selectList
		// new QueryWrapper<Supplier>().eq("is_del", 0) 构造查询条件：WHERE is_del = 0
		return this.list(new QueryWrapper<Supplier>().eq("is_del", 0));
	}

	@Override
	public Map<String, Object> supplierList(SupplierQuery supplierQuery) {
		QueryWrapper<Supplier> wrapper = new QueryWrapper<>();
		wrapper.eq("is_del", 0); // 只查未删除的供应商
		// 按供应商名称模糊搜索
		if (StringUtils.isNotBlank(supplierQuery.getSupplierName())) {
			wrapper.like("name", supplierQuery.getSupplierName());
		}
		wrapper.orderByAsc("id");

		Page<Supplier> page = new Page<>(supplierQuery.getPage(), supplierQuery.getLimit());
		IPage<Supplier> iPage = this.page(page, wrapper);

		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("count", iPage.getTotal());
		result.put("data", iPage.getRecords());
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveSupplier(Supplier supplier) {
		AssertUtil.isTrue(StringUtils.isBlank(supplier.getName()), "供应商名称不能为空");
		if (supplier.getId() == null) {
			// 新增：初始化 isDel=0
			supplier.setIsDel(0);
			this.save(supplier);
		} else {
			// 更新：只更新部分字段，防止覆盖 isDel 等
			Supplier exist = this.getById(supplier.getId());
			AssertUtil.isTrue(exist == null, "供应商不存在");
			exist.setName(supplier.getName());
			exist.setContact(supplier.getContact());
			exist.setNumber(supplier.getNumber());
			exist.setAddress(supplier.getAddress());
			this.updateById(exist);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteSupplier(String[] ids) {
		for (String idStr : ids) {
			int id = Integer.parseInt(idStr);
			Supplier supplier = this.getById(id);
			if (supplier != null) {
				supplier.setIsDel(1); // 逻辑删除
				this.updateById(supplier);
			}
		}
	}

}
