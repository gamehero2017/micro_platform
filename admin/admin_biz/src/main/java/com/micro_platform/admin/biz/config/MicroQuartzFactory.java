package com.micro_platform.admin.biz.config;

import com.micro_platform.admin.api.constants.MicroQuartzEnum;
import com.micro_platform.admin.api.entity.quartz.SysJob;
import lombok.SneakyThrows;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 动态任务工厂：用于执行动态任务调度
 *
 */
@DisallowConcurrentExecution
public class MicroQuartzFactory implements Job {

	/**
	 * 定时任务调用工厂
	 */
	@Autowired
	private MicroQuartzInvokeFactory microQuartzInvokeFactory;

	/**
	 * 执行定时任务
	 * @param jobExecutionContext 任务执行上下文
	 * @throws Exception 执行过程中可能抛出的异常
	 */
	@Override
	@SneakyThrows
	public void execute(JobExecutionContext jobExecutionContext) {
		SysJob sysJob = (SysJob) jobExecutionContext.getMergedJobDataMap()
			.get(MicroQuartzEnum.SCHEDULE_JOB_KEY.getType());
		microQuartzInvokeFactory.init(sysJob, jobExecutionContext.getTrigger());
	}

}
