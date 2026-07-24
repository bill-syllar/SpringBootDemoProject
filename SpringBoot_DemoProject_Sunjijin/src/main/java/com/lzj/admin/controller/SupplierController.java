package com.lzj.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lzj.admin.model.RespBean;
import com.lzj.admin.pojo.Supplier;
import com.lzj.admin.query.SupplierQuery;
import com.lzj.admin.service.SupplierService;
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

}
