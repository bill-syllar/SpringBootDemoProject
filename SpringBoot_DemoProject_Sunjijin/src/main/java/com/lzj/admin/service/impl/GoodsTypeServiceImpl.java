package com.lzj.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.lzj.admin.dto.TreeDto;
import com.lzj.admin.pojo.GoodsType;
import com.lzj.admin.mapper.GoodsTypeMapper;
import com.lzj.admin.service.GoodsTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lzj.admin.utils.AssertUtil;
import com.lzj.admin.utils.PageResultUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品表类型实现类
 * @author TianTian
 * @date 2022/1/19 14:51
 */
@Service
public class GoodsTypeServiceImpl extends ServiceImpl<GoodsTypeMapper, GoodsType> implements GoodsTypeService {

	@Override
	public List<TreeDto> queryAllGoodsTypes(Integer typeId) {
	    QueryWrapper<GoodsType> wrapper = new QueryWrapper<>();
	    wrapper.orderByAsc("id");
	    List<GoodsType> list = this.list(wrapper);

	    List<TreeDto> result = new ArrayList<>();
	    for (GoodsType gt : list) {
	        TreeDto dto = new TreeDto();
	        dto.setId(gt.getId());
	        dto.setpId(gt.getpId() == null ? -1 : gt.getpId());
	        dto.setName(gt.getName());
	        if (typeId != null && typeId.equals(gt.getId())) {
	            dto.setChecked(true);
	            dto.setOpen(true);  // 让选中的节点自动展开
	        }
	        result.add(dto);
	    }
	    
//	    System.out.println("数据库返回的记录数：" + list.size());
//	    for (GoodsType gt : list) {
//	        System.out.println("id=" + gt.getId() + ", name=" + gt.getName() + ", state=" + gt.getState());
//	    }
	    return result;
	}

	@Override
	public void saveGoodsType(GoodsType goodsType) {
		// 新增的子类别都是子节点
		goodsType.setState(0);  
	    if (StringUtils.isBlank(goodsType.getIcon())) {
	    	 // 默认图标
	        goodsType.setIcon("icon-folder"); 
	    }
	    this.save(goodsType);
		
	}
}
