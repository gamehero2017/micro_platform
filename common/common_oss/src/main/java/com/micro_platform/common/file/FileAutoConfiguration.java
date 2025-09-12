package com.micro_platform.common.file;

import com.micro_platform.common.file.core.FileProperties;
import com.micro_platform.common.file.local.LocalFileAutoConfiguration;
import com.micro_platform.common.file.oss.OssAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

/**
 * AWS 自动配置类
 */
@Import({ LocalFileAutoConfiguration.class, OssAutoConfiguration.class })
@EnableConfigurationProperties({ FileProperties.class })
public class FileAutoConfiguration {

}
