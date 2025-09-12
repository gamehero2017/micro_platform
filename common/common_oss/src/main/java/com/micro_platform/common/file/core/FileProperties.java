package com.micro_platform.common.file.core;

import com.micro_platform.common.file.local.LocalFileProperties;
import com.micro_platform.common.file.oss.OssProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

/**
 * 文件 配置信息
 *
 * bucket 设置公共读权限
 */
@Data
@ConfigurationProperties(prefix = "file")
public class FileProperties {

	/**
	 * 默认的存储桶名称
	 */
	private String bucketName = "local";

	/**
	 * 本地文件配置信息
	 */
	@NestedConfigurationProperty
	private LocalFileProperties local;

	/**
	 * oss 文件配置信息
	 */
	@NestedConfigurationProperty
	private OssProperties oss;

}
