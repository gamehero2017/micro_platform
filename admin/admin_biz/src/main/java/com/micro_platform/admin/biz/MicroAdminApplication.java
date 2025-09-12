package com.micro_platform.admin.biz;

import com.micro_platform.common.feign.annotation.EnableMicroFeignClients;
import com.micro_platform.common.security.annotation.EnableMicroResourceServer;
import com.micro_platform.common.swagger.annotation.EnableMicroDoc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户统一管理系统
 */
@EnableMicroDoc(value = "admin")
@EnableMicroFeignClients
@EnableMicroResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class MicroAdminApplication {

	public static void main(String[] args) {
		SpringApplication.run(MicroAdminApplication.class, args);
	}

}
