package com.lzj.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lzj.admin.dto.TreeDto;
import com.lzj.admin.mapper.MenuMapper;
import com.lzj.admin.pojo.Menu;
import com.lzj.admin.service.MenuService;
import com.lzj.admin.service.RoleMenuService;
import com.lzj.admin.utils.AssertUtil;
import com.lzj.admin.utils.PageResultUtil;
import com.lzj.admin.utils.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

	@Override
	public Map<String, Object> menuList() {
		List<Menu> list = this.list(new QueryWrapper<Menu>().eq("is_del", 0).orderByAsc("id"));
		Map<String, Object> result = new HashMap<>();
		result.put("code", 0);
		result.put("msg", "");
		result.put("data", list);
		return result;
	}

	@Override
	public void saveMenu(Menu menu) {
		menu.setIsDel(0);
		this.save(menu);

	}

	@Override
	public void updateMenu(Menu menu) {
		Menu exist = this.getById(menu.getId());
		if (exist != null) {
			exist.setName(menu.getName());
			exist.setAclValue(menu.getAclValue());
			exist.setGrade(menu.getGrade());
			exist.setUrl(menu.getUrl());
			exist.setpId(menu.getpId());
			this.updateById(exist);
		}

	}

	@Override
	public void deleteMenu(Integer id) {
		Menu menu = this.getById(id);
		if (menu != null) {
			// 逻辑删除
			menu.setIsDel(1);
			this.updateById(menu);
		}

	}

}
