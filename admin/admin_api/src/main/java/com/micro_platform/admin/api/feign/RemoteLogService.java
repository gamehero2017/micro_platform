package com.micro_platform.admin.api.feign;

import com.micro_platform.admin.api.entity.sys.SysLog;
import com.micro_platform.common.core.constant.ServiceNameConstants;
import com.micro_platform.common.core.util.R;
import com.micro_platform.common.feign.annotation.NoToken;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 远程日志服务接口
 */
@FeignClient(contextId = "remoteLogService", value = ServiceNameConstants.ADMIN_SERVICE)
public interface RemoteLogService {

	/**
	 * 保存日志 (异步多线程调用，无token)
	 * @param sysLog 日志实体
	 * @return succes、false
	 */
	@NoToken
	@PostMapping("/log/save")
	R<Boolean> saveLog(@RequestBody SysLog sysLog);

}
