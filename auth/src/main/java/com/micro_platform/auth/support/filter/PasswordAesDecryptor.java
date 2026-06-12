package com.micro_platform.auth.support.filter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 登录密码 AES 解密，兼容 Key/IV 分离与历史 Key=IV 方案
 */
@Slf4j
final class PasswordAesDecryptor {

	private static final String KEY_ALGORITHM = "AES";

	static {
		SecureUtil.disableBouncyCastle();
	}

	private PasswordAesDecryptor() {
	}

	static String decrypt(String encryptedPassword, String encodeKey, String encodeIv) {
		if (StrUtil.isBlank(encryptedPassword)) {
			return encryptedPassword;
		}
		for (String[] keyIv : buildKeyIvCandidates(encodeKey, encodeIv)) {
			try {
				AES aes = createAes(keyIv[0], keyIv[1]);
				String plain = aes.decryptStr(encryptedPassword);
				if (looksLikePlainPassword(plain)) {
					return plain;
				}
			}
			catch (Exception ex) {
				log.trace("AES 解密失败, key={}, iv={}", keyIv[0], keyIv[1]);
			}
		}
		log.warn("密码 AES 解密失败，将使用原始密文继续认证（请检查 security.encode-key / encode-iv 是否与前端一致）");
		return encryptedPassword;
	}

	private static boolean looksLikePlainPassword(String value) {
		if (StrUtil.isBlank(value)) {
			return false;
		}
		for (char c : value.toCharArray()) {
			if (c < 32 || c > 126) {
				return false;
			}
		}
		return true;
	}

	private static List<String[]> buildKeyIvCandidates(String encodeKey, String encodeIv) {
		Set<String> keys = new LinkedHashSet<>();
		if (StrUtil.isNotBlank(encodeKey)) {
			keys.add(encodeKey);
		}
		// 历史 Nacos / 前端常用密钥
		keys.add("Hi!MicroPlatform");
		keys.add("hi.microPlatform");

		List<String[]> candidates = new ArrayList<>();
		// 优先尝试历史 Key=IV 方案（与现有前端兼容）
		for (String key : keys) {
			candidates.add(new String[] { key, key });
		}
		if (StrUtil.isNotBlank(encodeKey) && StrUtil.isNotBlank(encodeIv)
				&& !StrUtil.equals(encodeKey, encodeIv)) {
			candidates.add(new String[] { encodeKey, encodeIv });
		}
		return candidates;
	}

	private static AES createAes(String key, String iv) {
		return new AES(Mode.CFB, Padding.NoPadding, new SecretKeySpec(key.getBytes(), KEY_ALGORITHM),
				new IvParameterSpec(iv.getBytes()));
	}

}
