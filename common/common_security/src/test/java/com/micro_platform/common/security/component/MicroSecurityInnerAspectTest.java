package com.micro_platform.common.security.component;

import com.micro_platform.common.core.constant.SecurityConstants;
import com.micro_platform.common.security.annotation.Inner;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MicroSecurityInnerAspectTest {

	@Mock
	private HttpServletRequest request;

	@Mock
	private JoinPoint joinPoint;

	@Mock
	private Signature signature;

	private InnerSecurityProperties innerSecurityProperties;

	private MicroSecurityInnerAspect aspect;

	@BeforeEach
	void setUp() {
		innerSecurityProperties = new InnerSecurityProperties();
		innerSecurityProperties.setToken("test-inner-token");
		aspect = new MicroSecurityInnerAspect(request, innerSecurityProperties);
		when(joinPoint.getSignature()).thenReturn(signature);
		when(signature.getName()).thenReturn("testMethod");
	}

	@Test
	void rejectWhenFromHeaderMissing() {
		when(request.getHeader(SecurityConstants.FROM)).thenReturn(null);
		assertThrows(AccessDeniedException.class, () -> aspect.around(joinPoint, enabledInner()));
	}

	@Test
	void rejectWhenInnerTokenMismatch() {
		when(request.getHeader(SecurityConstants.FROM)).thenReturn(SecurityConstants.FROM_IN);
		when(request.getHeader(SecurityConstants.INNER_TOKEN)).thenReturn("wrong-token");
		assertThrows(AccessDeniedException.class, () -> aspect.around(joinPoint, enabledInner()));
	}

	@Test
	void allowWhenFromAndTokenValid() {
		when(request.getHeader(SecurityConstants.FROM)).thenReturn(SecurityConstants.FROM_IN);
		when(request.getHeader(SecurityConstants.INNER_TOKEN)).thenReturn("test-inner-token");
		assertDoesNotThrow(() -> aspect.around(joinPoint, enabledInner()));
	}

	@Test
	void skipValidationWhenInnerDisabled() {
		assertDoesNotThrow(() -> aspect.around(joinPoint, disabledInner()));
	}

	private Inner enabledInner() {
		return new Inner() {
			@Override
			public Class<? extends java.lang.annotation.Annotation> annotationType() {
				return Inner.class;
			}

			@Override
			public boolean value() {
				return true;
			}

			@Override
			public String[] field() {
				return new String[0];
			}
		};
	}

	private Inner disabledInner() {
		return new Inner() {
			@Override
			public Class<? extends java.lang.annotation.Annotation> annotationType() {
				return Inner.class;
			}

			@Override
			public boolean value() {
				return false;
			}

			@Override
			public String[] field() {
				return new String[0];
			}
		};
	}

}
