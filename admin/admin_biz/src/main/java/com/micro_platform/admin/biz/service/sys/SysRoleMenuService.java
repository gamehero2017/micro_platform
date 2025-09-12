package com.micro_platform.admin.biz.service.sys;

import com.baomidou.mybatisplus.extension.service.IService;
import com.micro_platform.admin.api.entity.sys.SysRoleMenu;

/**
 * 角色菜单表服务接口
 */
public interface SysRoleMenuService extends IService<SysRoleMenu> {

	/**
	 * 更新角色菜单
	 * @param roleId 角色ID
	 * @param menuIds 菜单ID字符串，以逗号分隔
	 * @return 更新是否成功
	 */
	Boolean saveRoleMenus(Long roleId, String menuIds);

}
