package com.micro_platform.common.security.util;

import cn.hutool.core.util.StrUtil;
import com.micro_platform.admin.api.entity.sys.SysOauthClientDetails;
import com.micro_platform.common.core.constant.SecurityConstants;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * OAuth2 客户端密钥工具类
 */
public final class OauthClientSecretUtils {

	private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

	public static final String MASK = "******";

	private OauthClientSecretUtils() {
	}

	public static String encode(String rawSecret) {
		return ENCODER.encode(rawSecret);
	}

	public static boolean isEncoded(String secret) {
		return StrUtil.isNotBlank(secret)
				&& (secret.startsWith("$2a$") || secret.startsWith("$2b$") || secret.startsWith("$2y$"));
	}

	public static boolean isMask(String secret) {
		return MASK.equals(secret);
	}

	/**
	 * 保存/更新时解析密钥：掩码或空值保留原值，明文则加密
	 */
	public static String resolveSecret(String storedSecret, String inputSecret) {
		if (StrUtil.isBlank(inputSecret) || isMask(inputSecret)) {
			return storedSecret;
		}
		if (isEncoded(inputSecret)) {
			return inputSecret;
		}
		return encode(inputSecret);
	}

	/**
	 * 转换为 Spring Security RegisteredClient 所需的 clientSecret 格式
	 */
	public static String toClientSecret(String storedSecret) {
		if (isEncoded(storedSecret)) {
			return SecurityConstants.BCRYPT + storedSecret;
		}
		return SecurityConstants.NOOP + storedSecret;
	}

	public static void mask(SysOauthClientDetails details) {
		if (details != null) {
			details.setClientSecret(MASK);
		}
	}

}
