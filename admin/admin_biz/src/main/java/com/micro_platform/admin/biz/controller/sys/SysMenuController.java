package com.micro_platform.admin.biz.controller.sys;

import com.micro_platform.admin.api.entity.sys.SysMenu;
import com.micro_platform.admin.biz.service.sys.SysMenuService;
import com.micro_platform.common.core.util.R;
import com.micro_platform.common.log.annotation.SysLog;
import com.micro_platform.common.security.annotation.HasPermission;
import com.micro_platform.common.security.util.SecurityUtils;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 菜单管理控制器
 */
@RestController
@AllArgsConstructor
@RequestMapping("/menu")
@Tag(description = "menu", name = "菜单管理模块")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class SysMenuController {

	private final SysMenuService sysMenuService;

	/**
	 * 获取当前用户的树形菜单集合
	 * @param type 菜单类型
	 * @param parentId 父菜单ID
	 * @return 包含菜单数据的响应对象
	 */
	@GetMapping
	public R getUserMenu(String type, Long parentId) {
		// 获取符合条件的菜单
		Set<SysMenu> all = new HashSet<>();
		SecurityUtils.getRoles().forEach(roleId -> all.addAll(sysMenuService.findMenuByRoleId(roleId)));
		return R.ok(sysMenuService.filterMenu(all, type, parentId));
	}

	/**
	 * 获取树形菜单集合
	 * @param parentId 父节点ID
	 * @param menuName 菜单名称
	 * @param type 菜单类型
	 * @return 包含树形菜单的响应结果
	 */
	@GetMapping(value = "/tree")
	public R getMenuTree(Long parentId, String menuName, String type) {
		return R.ok(sysMenuService.getMenuTree(parentId, menuName, type));
	}

	/**
	 * 根据角色ID获取菜单树
	 * @param roleId 角色ID
	 * @return 包含菜单ID列表的响应结果
	 */
	@GetMapping("/tree/{roleId}")
	public R getRoleTree(@PathVariable Long roleId) {
		return R.ok(sysMenuService.findMenuByRoleId(roleId).stream().map(SysMenu::getMenuId).toList());
	}

	/**
	 * 通过ID查询菜单的详细信息
	 * @param id 菜单ID
	 * @return 包含菜单详细信息的响应对象
	 */
	@GetMapping("/{id}")
	public R getById(@PathVariable Long id) {
		return R.ok(sysMenuService.getById(id));
	}

	/**
	 * 新增菜单
	 * @param sysMenu 菜单信息
	 * @return 操作结果
	 */
	@SysLog("新增菜单")
	@PostMapping
	@HasPermission("sys_menu_add")
	public R saveMenu(@Valid @RequestBody SysMenu sysMenu) {
		sysMenuService.save(sysMenu);
		return R.ok(sysMenu);
	}

	/**
	 * 根据菜单ID删除菜单
	 * @param id 要删除的菜单ID
	 * @return 操作结果，成功返回success，失败返回false
	 */
	@SysLog("删除菜单")
	@DeleteMapping("/{id}")
	@HasPermission("sys_menu_del")
	public R removeById(@PathVariable Long id) {
		return sysMenuService.removeMenuById(id);
	}

	/**
	 * 更新菜单信息
	 * @param sysMenu 菜单对象
	 * @return 操作结果
	 */
	@SysLog("更新菜单")
	@PutMapping
	@HasPermission("sys_menu_edit")
	public R updateMenu(@Valid @RequestBody SysMenu sysMenu) {
		return R.ok(sysMenuService.updateMenuById(sysMenu));
	}

}
