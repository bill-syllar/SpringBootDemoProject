package com.lzj.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lzj.admin.model.RespBean;
import com.lzj.admin.pojo.Supplier;
import com.lzj.admin.query.SupplierQuery;
import com.lzj.admin.service.SupplierService;
import com.lzj.admin.utils.AssertUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.rmi.MarshalledObject;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/supplier")
public class SupplierController {
	
	@Autowired
	private SupplierService supplierService;

    @RequestMapping("index" )
    public String index(){
        return "/supplier/supplier";
    }
    
    
    @PostMapping("/allGoodsSuppliers")
    @ResponseBody 
    public List<Supplier> allGoodsSuppliers() {
        // 查询 is_del = 0 的供应商，按名称排序
    	System.out.println("========= 进入 allGoodsSuppliers 方法 ========="); 
        QueryWrapper<Supplier> wrapper = new QueryWrapper<>();
        wrapper.eq("is_del", 0);
        wrapper.orderByAsc("name");
        List<Supplier> list = supplierService.list(wrapper);
        System.out.println("========= 查询结果数量：" + list.size() + " =========");
        return supplierService.list(wrapper);
    }
    
    @RequestMapping("/list")
    @ResponseBody
    public Map<String, Object> list(SupplierQuery supplierQuery) {
        return supplierService.supplierList(supplierQuery);
    }
    
    @RequestMapping("addOrUpdateSupplierPage")
    public String addOrUpdateSupplierPage(Integer id, Model model) {
        if (id != null) {
            Supplier supplier = supplierService.getById(id);
            model.addAttribute("supplier", supplier);
        }
        return "supplier/add_update";
    }
    
    @RequestMapping("save")
    @ResponseBody
    public RespBean save(Supplier supplier) {
        supplierService.saveSupplier(supplier);
        return RespBean.success("保存成功");
    }
    
    @RequestMapping("update")
    @ResponseBody
    public RespBean update(Supplier supplier) {
        supplierService.saveSupplier(supplier);
        return RespBean.success("更新成功");
    }
    
    @RequestMapping("delete")
    @ResponseBody
    public RespBean delete(String[] ids) {
        AssertUtil.isTrue(ids == null || ids.length == 0, "请选择要删除的记录");
        supplierService.deleteSupplier(ids);
        return RespBean.success("删除成功");
    }

}
