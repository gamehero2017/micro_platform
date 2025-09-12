package com.micro_platform.admin.biz.serviceImpl.quartz;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.micro_platform.admin.api.entity.quartz.SysJob;
import com.micro_platform.admin.biz.mapper.quartz.SysJobMapper;
import com.micro_platform.admin.biz.service.quartz.SysJobService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 定时任务调度服务实现类
 */
@Service
@AllArgsConstructor
public class SysJobServiceImpl extends ServiceImpl<SysJobMapper, SysJob> implements SysJobService {

}
