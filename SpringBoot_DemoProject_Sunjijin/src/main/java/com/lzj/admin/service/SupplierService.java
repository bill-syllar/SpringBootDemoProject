package com.lzj.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lzj.admin.pojo.Supplier;
import com.lzj.admin.query.SupplierQuery;

import java.util.List;
import java.util.Map;

/**
 * 供应商服务类
 * 
 * @author TianTian
 * @date 2022/1/19 13:59
 */
public interface SupplierService extends IService<Supplier> {

	List<Supplier> listAvailableSuppliers();

	Map<String, Object> supplierList(SupplierQuery supplierQuery);

	void saveSupplier(Supplier supplier);

	void deleteSupplier(String[] ids);

}
