package com.micro_platform.common.log.init;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.stereotype.Component;

/**
 * 应用日志初始化类：通过环境变量注入 logging.file 自动维护 Spring Boot Admin Logger Viewer
 */
@Component
public class ApplicationLoggerInitializer implements EnvironmentPostProcessor, Ordered {

	/**
	 * 后处理环境配置，设置日志路径和相关系统属性
	 * @param environment 可配置的环境对象
	 * @param application Spring应用对象
	 */
	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		String appName = environment.getProperty("spring.application.name");
		// 这里属于非常早期的启动阶段：远程配置中心（如 nacos config）大概率尚未合并完成
		// 因此优先从 JVM 参数 / 系统环境变量读取，兜底再从 Spring Environment 读取
		String logBase = System.getProperty("LOGGING_PATH");
		if (logBase == null || logBase.isBlank()) {
			logBase = System.getenv("LOGGING_PATH");
		}
		if (logBase == null || logBase.isBlank()) {
			logBase = environment.getProperty("LOGGING_PATH", "logs");
		}

		// spring boot admin 直接加载日志
		System.setProperty("logging.file.name", String.format("%s/%s/debug.log", logBase, appName));

		// 避免各种依赖的地方组件造成 BeanPostProcessorChecker 警告
		System.setProperty("logging.level.org.springframework.context.support.PostProcessorRegistrationDelegate",
				"ERROR");

		// 避免 sentinel 1.8.4+ 心跳日志过大
        System.setProperty("csp.logging.dir", logBase);
		System.setProperty("csp.sentinel.log.level", "OFF");

		// 避免 sentinel 健康检查 server
		System.setProperty("management.health.sentinel.enabled", "false");

        System.setProperty("JM.LOG.PATH", logBase);
        System.setProperty("JM.SNAPSHOT.PATH", logBase);
	}

	@Override
	public int getOrder() {
		return Ordered.LOWEST_PRECEDENCE;
	}

}
