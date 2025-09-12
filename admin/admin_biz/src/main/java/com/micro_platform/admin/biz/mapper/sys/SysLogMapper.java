package com.micro_platform.admin.biz.mapper.sys;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.micro_platform.admin.api.entity.sys.SysLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统日志表 Mapper 接口
 */
@Mapper
public interface SysLogMapper extends BaseMapper<SysLog> {

}
