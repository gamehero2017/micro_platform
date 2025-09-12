package com.micro_platform.admin.biz.mapper.quartz;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.micro_platform.admin.api.entity.quartz.SysJobLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务执行日志表 Mapper 接口
 *
 */
@Mapper
public interface SysJobLogMapper extends BaseMapper<SysJobLog> {

}
