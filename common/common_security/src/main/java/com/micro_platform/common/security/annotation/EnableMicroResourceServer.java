
package com.micro_platform.common.security.annotation;

import com.micro_platform.common.security.component.MicroResourceServerAutoConfiguration;
import com.micro_platform.common.security.component.MicroResourceServerConfiguration;
import com.micro_platform.common.security.feign.MicroFeignClientConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 启用资源服务器注解
 * <p>
 * 通过导入相关配置类启用资源服务器功能
 *
 */
@Documented
@Inherited
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Import({ MicroResourceServerAutoConfiguration.class, MicroResourceServerConfiguration.class,
		MicroFeignClientConfiguration.class })
public @interface EnableMicroResourceServer {

}
