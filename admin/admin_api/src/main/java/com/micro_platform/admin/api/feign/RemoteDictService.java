package com.micro_platform.admin.api.feign;

import com.micro_platform.admin.api.entity.sys.SysDictItem;
import com.micro_platform.common.core.constant.ServiceNameConstants;
import com.micro_platform.common.core.util.R;
import com.micro_platform.common.feign.annotation.NoToken;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 远程字典服务接口
 */
@FeignClient(contextId = "remoteDictService", value = ServiceNameConstants.ADMIN_SERVICE)
public interface RemoteDictService {

	/**
	 * 通过字典类型查找字典
	 * @param type 字典类型
	 * @return 同类型字典
	 */
	@NoToken
	@GetMapping("/dict/remote/type/{type}")
	R<List<SysDictItem>> getDictByType(@PathVariable("type") String type);

}
