package com.lzj.admin.controller;

import com.lzj.admin.dto.TreeDto;
import com.lzj.admin.model.RespBean;
import com.lzj.admin.pojo.GoodsType;
import com.lzj.admin.service.GoodsTypeService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author TianTian
 * @date 2022/1/19 8:36
 */
@Controller
@RequestMapping("/goodsType")
public class GoodsTypeController {

	@Autowired
	private GoodsTypeService goodsTypeService;

	@PostMapping("/queryAllGoodsTypes")
	@ResponseBody
	public List<TreeDto> queryAllGoodsTypes(Integer typeId) {
		return goodsTypeService.queryAllGoodsTypes(typeId);
	}
	
	@RequestMapping("/index")
	public String toGoodsTypes() {
		return "goodsType/goods_type";
	}
	
	@RequestMapping("/list")
	@ResponseBody
	public Map<String, Object> list() {
		// 查询所有类别
	    List<GoodsType> list = goodsTypeService.list();   
	    Map<String, Object> result = new HashMap<>();
	    result.put("code", 0);
	    result.put("msg", "");
	    result.put("data", list);
	    return result;
	}
	
	@RequestMapping("/addGoodsTypePage")
	public String addGoodsTypePage(Integer pId, Model model) {
	    model.addAttribute("pId", pId);
	    return "goodsType/add";   
	}
	
	@RequestMapping("/save")
	@ResponseBody
	public RespBean save(GoodsType goodsType) {
	    goodsTypeService.saveGoodsType(goodsType);
	    return RespBean.success("添加成功");
	}
	
	@RequestMapping("/delete")
	@ResponseBody
	public RespBean delete(Integer id) {
	    goodsTypeService.removeById(id);
	    return RespBean.success("删除成功");
	}
}
