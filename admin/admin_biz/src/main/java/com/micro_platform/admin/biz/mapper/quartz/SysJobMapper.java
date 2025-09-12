package com.micro_platform.admin.biz.mapper.quartz;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.micro_platform.admin.api.entity.quartz.SysJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务调度表 Mapper 接口
 */
@Mapper
public interface SysJobMapper extends BaseMapper<SysJob> {

}
