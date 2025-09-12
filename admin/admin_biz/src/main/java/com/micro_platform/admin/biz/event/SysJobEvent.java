package com.micro_platform.admin.biz.event;

import com.micro_platform.admin.api.entity.quartz.SysJob;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.quartz.Trigger;

/**
 * 系统任务事件类，用于封装定时任务及其触发器
 */
@Getter
@AllArgsConstructor
public class SysJobEvent {

	private final SysJob sysJob;

	private final Trigger trigger;

}
