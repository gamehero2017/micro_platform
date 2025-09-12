package com.micro_platform.admin.biz.util.vo;

import lombok.Data;

@Data
public class SqlDto {

	/**
	 * 数据源ID
	 */
	private String dsName;

	/**
	 * sql脚本
	 */
	private String sql;

}
