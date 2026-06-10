
package com.micro_platform.auth;

import com.micro_platform.common.feign.annotation.EnableMicroFeignClients;
import com.micro_platform.common.swagger.annotation.EnableMicroDoc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 认证授权中心应用启动类
 */
@EnableMicroDoc("auth")
@EnableMicroFeignClients
@EnableDiscoveryClient
@SpringBootApplication
public class MicroAuthApplication {

	public static void main(String[] args) {
		SpringApplication.run(MicroAuthApplication.class, args);
	}

}
