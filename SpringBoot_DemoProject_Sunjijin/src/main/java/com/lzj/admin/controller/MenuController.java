package com.lzj.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lzj.admin.dto.TreeDto;
import com.lzj.admin.model.RespBean;
import com.lzj.admin.pojo.Menu;
import com.lzj.admin.service.MenuService;
import com.sun.org.apache.xpath.internal.operations.Mod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单控制器
 * 
 * @author TianTian
 * @date 2022/1/14 15:40
 */
@Controller
@RequestMapping("/menu")
public class MenuController {

	@Autowired
	private MenuService menuService;

	@RequestMapping("index")
	public String index() {
		return "menu/menu";
	}

	/** 菜单列表数据（树形表格） */
	@RequestMapping("list")
	@ResponseBody
	public Map<String, Object> list() {
		return menuService.menuList();
	}

	/** 添加菜单页面 */
	@RequestMapping("addMenuPage")
	public String addMenuPage(Integer grade, Integer pId, Model model) {
		model.addAttribute("grade", grade);
		model.addAttribute("pId", pId);
		return "menu/add";
	}

	/** 修改菜单页面 */
	@RequestMapping("updateMenuPage")
	public String updateMenuPage(Integer id, Model model) {
		Menu menu = menuService.getById(id);
		model.addAttribute("menu", menu);
		return "menu/update";
	}

	/** 保存（新增） */
	@RequestMapping("save")
	@ResponseBody
	public RespBean save(Menu menu) {
		menuService.saveMenu(menu);
		return RespBean.success("添加成功");
	}

	/** 更新 */
	@RequestMapping("update")
	@ResponseBody
	public RespBean update(Menu menu) {
		menuService.updateMenu(menu);
		return RespBean.success("更新成功");
	}

	/** 删除 */
	@RequestMapping("delete")
	@ResponseBody
	public RespBean delete(Integer id) {
		menuService.deleteMenu(id);
		return RespBean.success("删除成功");
	}
}
