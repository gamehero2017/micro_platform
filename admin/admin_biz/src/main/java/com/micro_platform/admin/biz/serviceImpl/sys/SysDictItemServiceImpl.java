package com.micro_platform.admin.biz.serviceImpl.sys;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.micro_platform.admin.api.entity.sys.SysDict;
import com.micro_platform.admin.api.entity.sys.SysDictItem;
import com.micro_platform.admin.biz.mapper.sys.SysDictItemMapper;
import com.micro_platform.admin.biz.service.sys.SysDictItemService;
import com.micro_platform.admin.biz.service.sys.SysDictService;
import com.micro_platform.common.core.constant.CacheConstants;
import com.micro_platform.common.core.constant.enums.DictTypeEnum;
import com.micro_platform.common.core.exception.ErrorCodes;
import com.micro_platform.common.core.util.MsgUtils;
import com.micro_platform.common.core.util.R;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

/**
 * 字典项服务实现类
 */
@Service
@AllArgsConstructor
public class SysDictItemServiceImpl extends ServiceImpl<SysDictItemMapper, SysDictItem> implements SysDictItemService {

	private final SysDictService dictService;

	/**
	 * 删除字典项
	 * @param id 字典项ID
	 * @return 操作结果
	 * @see R
	 */
	@Override
	@CacheEvict(value = CacheConstants.DICT_DETAILS, allEntries = true)
	public R removeDictItem(Long id) {
		// 根据ID查询字典ID
		SysDictItem dictItem = this.getById(id);
		SysDict dict = dictService.getById(dictItem.getDictId());
		// 系统内置
		if (DictTypeEnum.SYSTEM.getType().equals(dict.getSystemFlag())) {
			return R.failed(MsgUtils.getMessage(ErrorCodes.SYS_DICT_DELETE_SYSTEM));
		}
		return R.ok(this.removeById(id));
	}

	/**
	 * 更新字典项
	 * @param item 需要更新的字典项
	 * @return 操作结果，包含成功或失败信息
	 * @see R
	 */
	@Override
	@CacheEvict(value = CacheConstants.DICT_DETAILS, key = "#item.dictType")
	public R updateDictItem(SysDictItem item) {
		// 查询字典
		SysDict dict = dictService.getById(item.getDictId());
		// 系统内置
		if (DictTypeEnum.SYSTEM.getType().equals(dict.getSystemFlag())) {
			return R.failed(MsgUtils.getMessage(ErrorCodes.SYS_DICT_UPDATE_SYSTEM));
		}
		return R.ok(this.updateById(item));
	}

}
