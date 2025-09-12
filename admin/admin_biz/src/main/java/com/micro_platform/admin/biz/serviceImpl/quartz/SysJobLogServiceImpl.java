package com.micro_platform.admin.biz.serviceImpl.quartz;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.micro_platform.admin.api.entity.quartz.SysJobLog;
import com.micro_platform.admin.biz.mapper.quartz.SysJobLogMapper;
import com.micro_platform.admin.biz.service.quartz.SysJobLogService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 定时任务执行日志服务实现类
 *
 */
@Service
@AllArgsConstructor
public class SysJobLogServiceImpl extends ServiceImpl<SysJobLogMapper, SysJobLog> implements SysJobLogService {

}
