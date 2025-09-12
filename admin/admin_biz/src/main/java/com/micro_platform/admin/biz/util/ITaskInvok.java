package com.micro_platform.admin.biz.util;

import com.micro_platform.admin.api.entity.quartz.SysJob;
import com.micro_platform.admin.api.exception.TaskException;

/**
 * 定时任务反射实现接口
 */
public interface ITaskInvok {

	/**
	 * 执行反射方法
	 * @param sysJob 任务配置类
	 * @throws TaskException 执行任务时可能抛出的异常
	 */
	void invokMethod(SysJob sysJob) throws TaskException;

}
