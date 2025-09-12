package com.micro_platform.admin.biz.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.micro_platform.admin.api.dto.SysLogDTO;
import com.micro_platform.admin.api.entity.sys.SysLog;

import java.util.List;

/**
 * <p>
 * 日志表 服务类
 * </p>
 */
public interface SysLogService extends IService<SysLog> {

	/**
	 * 分页查询系统日志
	 * @param page 分页对象
	 * @param sysLog 系统日志
	 * @return 系统日志分页数据
	 */
	Page getLogPage(Page page, SysLogDTO sysLog);

	/**
	 * 保存日志
	 * @param sysLog 日志实体
	 * @return Boolean
	 */
	Boolean saveLog(SysLog sysLog);

	/**
	 * 查询日志列表
	 * @param sysLog 查询条件
	 * @return 日志列表
	 */
	List<SysLog> listLogs(SysLogDTO sysLog);

}
