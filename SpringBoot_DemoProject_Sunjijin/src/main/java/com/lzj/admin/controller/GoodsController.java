package com.lzj.admin.controller;

import com.lzj.admin.model.RespBean;
import com.lzj.admin.pojo.Goods;
import com.lzj.admin.pojo.GoodsType;
import com.lzj.admin.query.GoodsQuery;
import com.lzj.admin.service.GoodsService;
import com.lzj.admin.service.GoodsTypeService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 商品控制器
 * 
 * @author TianTian
 * @date 2022/1/18 22:50
 */
@Controller
@RequestMapping("/goods")
public class GoodsController {
	@Autowired
	private GoodsService goodsService;
	@Resource
	private GoodsTypeService goodsTypeService;

	@RequestMapping("/toGoodsTypePage")
	public String toGoodsTypePage(@RequestParam(required = false) Integer typeId, Model model) {
		model.addAttribute("typeId", typeId);
		return "goods/goods_type";
	}

	@RequestMapping("/list")
	@ResponseBody
	public Map<String, Object> list(GoodsQuery goodsQuery) {
		return goodsService.queryGoodsList(goodsQuery);
	}

	@RequestMapping("/index")
	public String toGoodsIndexpage() {
		return "goods/goods";
	}

	@RequestMapping("/addOrUpdateGoodsPage")
	public String addOrUpdateGoodsPage(Integer id, @RequestParam(required = false) Integer typeId, Model model) {
		if (id != null) {
			Goods goods = goodsService.getById(id);
			model.addAttribute("goods", goods);
			// 回显商品类别信息
			if (goods.getTypeId() != null) {
				GoodsType goodsType = goodsTypeService.getById(goods.getTypeId());
				model.addAttribute("goodsType", goodsType);
			}
		}
		if (typeId != null) {
			model.addAttribute("typeId", typeId);
		}
		return "goods/add_update";
	}

	@RequestMapping("/save")
	@ResponseBody
	public RespBean save(Goods goods) {
		goodsService.saveGoods(goods);
		return RespBean.success("商品保存成功");
	}

	@RequestMapping("/update")
	@ResponseBody
	public RespBean update(Goods goods) {
		goodsService.saveGoods(goods);
		return RespBean.success("商品更新成功");
	}

	@RequestMapping("/delete")
	@ResponseBody
	public RespBean delete(Integer id) {
		goodsService.deleteGoods(id);
		return RespBean.success("删除成功");
	}

}
