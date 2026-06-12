package com.micro_platform.common.security.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OauthClientSecretUtilsTest {

	@Test
	void encodeAndDetectEncodedSecret() {
		String encoded = OauthClientSecretUtils.encode("client-secret");
		assertTrue(OauthClientSecretUtils.isEncoded(encoded));
		assertTrue(OauthClientSecretUtils.toClientSecret(encoded).startsWith("{bcrypt}"));
	}

	@Test
	void resolveSecretKeepsStoredWhenMaskProvided() {
		String stored = OauthClientSecretUtils.encode("old-secret");
		assertEquals(stored, OauthClientSecretUtils.resolveSecret(stored, OauthClientSecretUtils.MASK));
	}

	@Test
	void resolveSecretEncodesPlainInput() {
		String resolved = OauthClientSecretUtils.resolveSecret(null, "plain-secret");
		assertTrue(OauthClientSecretUtils.isEncoded(resolved));
		assertNotEquals("plain-secret", resolved);
	}

	@Test
	void noopFallbackForLegacyPlainSecret() {
		assertEquals("{noop}legacy-secret", OauthClientSecretUtils.toClientSecret("legacy-secret"));
	}

	@Test
	void maskReplacesSecretWithPlaceholder() {
		var details = new com.micro_platform.admin.api.entity.sys.SysOauthClientDetails();
		details.setClientSecret("secret");
		OauthClientSecretUtils.mask(details);
		assertEquals(OauthClientSecretUtils.MASK, details.getClientSecret());
	}

}
