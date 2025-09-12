package com.micro_platform.admin.biz.service.sys;

import com.baomidou.mybatisplus.extension.service.IService;
import com.micro_platform.admin.api.entity.sys.SysDictItem;
import com.micro_platform.common.core.util.R;

/**
 * 字典项服务接口
 */
public interface SysDictItemService extends IService<SysDictItem> {

	/**
	 * 删除字典项
	 * @param id 字典项ID
	 * @return 操作结果
	 */
	R removeDictItem(Long id);

	/**
	 * 更新字典项
	 * @param item 需要更新的字典项
	 * @return 操作结果
	 */
	R updateDictItem(SysDictItem item);

}
