package com.micro_platform.admin.biz.mapper.sys;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.micro_platform.admin.api.entity.sys.SysPost;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 岗位信息表 Mapper 接口
 */
@Mapper
public interface SysPostMapper extends BaseMapper<SysPost> {

	/**
	 * 通过用户ID，查询岗位信息
	 * @param userId 用户id
	 * @return 岗位信息
	 */
	List<SysPost> listPostsByUserId(Long userId);

}
