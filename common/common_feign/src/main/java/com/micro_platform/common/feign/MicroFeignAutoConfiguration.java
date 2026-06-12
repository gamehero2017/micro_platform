package com.micro_platform.common.feign;

import com.alibaba.cloud.sentinel.feign.SentinelFeignAutoConfiguration;
import com.micro_platform.common.feign.core.MicroFeignInnerRequestInterceptor;
import com.micro_platform.common.feign.core.MicroFeignRequestCloseInterceptor;
import com.micro_platform.common.feign.sentinel.ext.MicroSentinelFeign;
import feign.Feign;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.MicroFeignClientsRegistrar;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Scope;

/**
 * Sentinel Feign 自动配置类
 */
@Configuration(proxyBeanMethods = false)
@Import(MicroFeignClientsRegistrar.class)
@AutoConfigureBefore(SentinelFeignAutoConfiguration.class)
public class MicroFeignAutoConfiguration {

	/**
	 * 创建Feign.Builder实例，支持Sentinel功能
	 * @return Feign.Builder实例
	 * @ConditionalOnMissingBean 当容器中不存在该类型bean时创建
	 * @ConditionalOnProperty 当配置feign.sentinel.enabled为true时生效
	 * @Scope 指定bean作用域为prototype
	 */
	@Bean
	@Scope("prototype")
	@ConditionalOnMissingBean
	@ConditionalOnProperty(name = "feign.sentinel.enabled")
	public Feign.Builder feignSentinelBuilder() {
		return MicroSentinelFeign.builder();
	}

	/**
	 * 创建并返回MicroFeignRequestCloseInterceptor实例
	 * @return MicroFeignRequestCloseInterceptor实例
	 */
	@Bean
	public MicroFeignRequestCloseInterceptor microFeignRequestCloseInterceptor() {
		return new MicroFeignRequestCloseInterceptor();
	}

	/**
	 * 创建并返回MicroFeignInnerRequestInterceptor实例
	 * @return MicroFeignInnerRequestInterceptor 内部请求拦截器实例
	 */
	@Bean
	public MicroFeignInnerRequestInterceptor microFeignInnerRequestInterceptor(
			@Value("${security.inner.token:}") String innerToken) {
		return new MicroFeignInnerRequestInterceptor(innerToken);
	}

}
