package com.micro_platform.gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro_platform.gateway.filter.MicroRequestGlobalFilter;
import com.micro_platform.gateway.handler.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 网关配置类
 */
@Configuration(proxyBeanMethods = false)
public class GatewayConfiguration {
//microRequestGlobalFilter
	@Bean
	public MicroRequestGlobalFilter microRequestGlobalFilter() {
		return new MicroRequestGlobalFilter();
	}

	/**
	 * 创建全局异常处理程序
	 * @param objectMapper 对象映射器
	 * @return 全局异常处理程序
	 */
	@Bean
	public GlobalExceptionHandler globalExceptionHandler(ObjectMapper objectMapper) {
		return new GlobalExceptionHandler(objectMapper);
	}

}
