package com.micro_platform.common.xss;

import com.micro_platform.common.xss.config.MicroXssProperties;
import com.micro_platform.common.xss.core.DefaultXssCleaner;
import com.micro_platform.common.xss.core.FormXssClean;
import com.micro_platform.common.xss.core.JacksonXssClean;
import com.micro_platform.common.xss.core.XssCleaner;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Jackson XSS 自动配置类
 */
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(MicroXssProperties.class)
@ConditionalOnProperty(prefix = MicroXssProperties.PREFIX, name = "enabled",
		havingValue = "true", matchIfMissing = true)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class MicroXssAutoConfiguration implements WebMvcConfigurer {

	private final MicroXssProperties xssProperties;

	/**
	 * 创建XSS清理器Bean
	 * @param properties XSS配置属性
	 * @return XSS清理器实例
	 * @see DefaultXssCleaner
	 */
	@Bean
	@ConditionalOnMissingBean
	public XssCleaner xssCleaner(MicroXssProperties properties) {
		return new DefaultXssCleaner(properties);
	}

	/**
	 * 创建FormXssClean实例
	 * @param properties MicroXss配置属性
	 * @param xssCleaner XSS清理器
	 * @return FormXssClean实例
	 */
	@Bean
	public FormXssClean formXssClean(MicroXssProperties properties,
									 XssCleaner xssCleaner) {
		return new FormXssClean(properties, xssCleaner);
	}

	/**
	 * 创建Jackson2ObjectMapperBuilderCustomizer Bean，用于XSS防护
	 * @param properties XSS配置属性
	 * @param xssCleaner XSS清理器
	 * @return 自定义的Jackson2ObjectMapperBuilder
	 */
	@Bean
	public Jackson2ObjectMapperBuilderCustomizer xssJacksonCustomizer(
			MicroXssProperties properties, XssCleaner xssCleaner) {
		return builder -> builder.deserializerByType(String.class, new JacksonXssClean(properties, xssCleaner));
	}

	/**
	 * 添加XSS拦截器
	 * @param registry 拦截器注册器
	 */
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		List<String> patterns = xssProperties.getPathPatterns();
		if (patterns.isEmpty()) {
			patterns.add("/**");
		}
		com.micro_platform.common.xss.core.XssCleanInterceptor interceptor = new com.micro_platform.common.xss.core.XssCleanInterceptor(
				xssProperties);
		registry.addInterceptor(interceptor)
			.addPathPatterns(patterns)
			.excludePathPatterns(xssProperties.getPathExcludePatterns())
			.order(Ordered.LOWEST_PRECEDENCE);
	}

}
