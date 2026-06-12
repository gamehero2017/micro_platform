package com.micro_platform.common.security.component;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微服务内部调用安全配置
 */
@Data
@ConfigurationProperties(prefix = "security.inner")
public class InnerSecurityProperties {

	/**
	 * 内部调用令牌，Feign 调用 @Inner 接口时需携带
	 */
	private String token = "";

}
