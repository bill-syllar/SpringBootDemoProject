package com.lzj.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lzj.admin.mapper.MenuMapper;
import com.lzj.admin.mapper.RoleMenuMapper;
import com.lzj.admin.pojo.Menu;
import com.lzj.admin.pojo.RoleMenu;
import com.lzj.admin.service.RoleMenuService;
import org.springframework.boot.autoconfigure.rsocket.RSocketProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {
  @Override
  public List<Integer> queryExRoles(Integer roles) {
    return this.baseMapper.queryExRoles(roles);
  }

  @Override
  public List<String> findAuthoritiesByRoleName(List<String> roleName) {
	  System.out.println("【调试】RoleMenuService 收到角色: " + roleName);
      if (roleName.isEmpty()) {
          return roleName;
      }
      List<String> result = this.baseMapper.findAuthoritiesByRoleName(roleName);
      System.out.println("【调试】RoleMenuService 查到权限: " + result);
      return result;
  }
}
