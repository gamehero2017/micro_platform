package com.micro_platform.common.security.component;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 内部调用安全自动配置
 */
@AutoConfiguration
@EnableConfigurationProperties(InnerSecurityProperties.class)
public class MicroInnerSecurityAutoConfiguration {

}
