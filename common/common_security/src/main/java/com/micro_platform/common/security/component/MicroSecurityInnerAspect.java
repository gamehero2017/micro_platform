package com.micro_platform.common.security.component;

import cn.hutool.core.util.StrUtil;
import com.micro_platform.common.core.constant.SecurityConstants;
import com.micro_platform.common.security.annotation.Inner;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.access.AccessDeniedException;

/**
 * 服务间接口不鉴权处理切面
 *
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class MicroSecurityInnerAspect implements Ordered {

	private final HttpServletRequest request;

	private final InnerSecurityProperties innerSecurityProperties;

	/**
	 * 环绕通知，用于检查内部调用权限
	 * @param point 切点对象
	 * @param inner 内部调用注解
	 * @throws AccessDeniedException 当无权限访问时抛出异常
	 */
	@Before("@within(inner) || @annotation(inner)")
	public void around(JoinPoint point, Inner inner) {
		// 实际注入的inner实体由表达式后一个注解决定，即是方法上的@Inner注解实体，若方法上无@Inner注解，则获取类上的
		if (inner == null) {
			Class<?> clazz = point.getTarget().getClass();
			inner = AnnotationUtils.findAnnotation(clazz, Inner.class);
		}
		if (inner == null || !inner.value()) {
			return;
		}
		String fromHeader = request.getHeader(SecurityConstants.FROM);
		if (!StrUtil.equals(SecurityConstants.FROM_IN, fromHeader)) {
			log.warn("访问接口 {} 缺少内部来源标识", point.getSignature().getName());
			throw new AccessDeniedException("Access is denied");
		}
		String configuredToken = innerSecurityProperties.getToken();
		if (StrUtil.isNotBlank(configuredToken)) {
			String tokenHeader = request.getHeader(SecurityConstants.INNER_TOKEN);
			if (!StrUtil.equals(configuredToken, tokenHeader)) {
				log.warn("访问接口 {} 内部令牌校验失败", point.getSignature().getName());
				throw new AccessDeniedException("Access is denied");
			}
		}
		else {
			log.warn("security.inner.token 未配置，@Inner 接口仅依赖 from 请求头，生产环境请务必配置");
		}
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE + 1;
	}

}
