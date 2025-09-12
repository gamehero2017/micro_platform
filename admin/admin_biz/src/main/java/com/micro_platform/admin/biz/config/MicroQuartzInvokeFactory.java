package com.micro_platform.admin.biz.config;

import com.micro_platform.admin.api.entity.quartz.SysJob;
import com.micro_platform.admin.biz.event.SysJobEvent;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.aspectj.lang.annotation.Aspect;
import org.quartz.Trigger;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * 定时任务调用工厂类 用于初始化并发布定时任务事件
 */
@Aspect
@Service
@AllArgsConstructor
public class MicroQuartzInvokeFactory {

	private final ApplicationEventPublisher publisher;

	/**
	 * 初始化并发布定时任务事件
	 * @param sysJob 系统任务对象
	 * @param trigger 任务触发器
	 */
	@SneakyThrows
	void init(SysJob sysJob, Trigger trigger) {
		publisher.publishEvent(new SysJobEvent(sysJob, trigger));
	}

}
