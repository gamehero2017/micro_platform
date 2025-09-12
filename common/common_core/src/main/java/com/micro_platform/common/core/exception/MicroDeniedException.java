
package com.micro_platform.common.core.exception;

import lombok.NoArgsConstructor;

/**
 * 授权拒绝异常类
 */
@NoArgsConstructor
public class MicroDeniedException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public MicroDeniedException(String message) {
		super(message);
	}

	public MicroDeniedException(Throwable cause) {
		super(cause);
	}

	public MicroDeniedException(String message, Throwable cause) {
		super(message, cause);
	}

	public MicroDeniedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
