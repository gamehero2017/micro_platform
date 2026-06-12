package com.micro_platform.auth.support.filter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PasswordAesDecryptorTest {

	@Test
	void decryptWithLegacyKeyAsIv() {
		// 前端历史方案：Key 与 IV 均为 Hi!MicroPlatform
		String encrypted = legacyEncrypt("123456", "Hi!MicroPlatform", "Hi!MicroPlatform");
		String plain = PasswordAesDecryptor.decrypt(encrypted, "Hi!MicroPlatform", "MicroPlatform!Hi");
		assertEquals("123456", plain);
	}

	@Test
	void decryptWithSeparatedKeyAndIv() {
		String encrypted = legacyEncrypt("123456", "Hi!MicroPlatform", "MicroPlatform!Hi");
		String plain = PasswordAesDecryptor.decrypt(encrypted, "Hi!MicroPlatform", "MicroPlatform!Hi");
		assertEquals("123456", plain);
	}

	private static String legacyEncrypt(String plain, String key, String iv) {
		cn.hutool.crypto.symmetric.AES aes = new cn.hutool.crypto.symmetric.AES(cn.hutool.crypto.Mode.CFB,
				cn.hutool.crypto.Padding.NoPadding,
				new javax.crypto.spec.SecretKeySpec(key.getBytes(), "AES"),
				new javax.crypto.spec.IvParameterSpec(iv.getBytes()));
		return aes.encryptBase64(plain);
	}

}
