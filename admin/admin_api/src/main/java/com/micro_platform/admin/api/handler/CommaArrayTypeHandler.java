package com.micro_platform.admin.api.handler;

import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;

import java.lang.reflect.Field;

/**
 * 包名称： com.micro_platform.admin.api.handler
 * 类名称：CommaArrayTypeHandler
 * 类描述：TODO
 * 创建人：@author wangwenhao
 * 创建时间：2026-04-16 13:57
 *
 */
public class CommaArrayTypeHandler extends AbstractJsonTypeHandler<String[]> {

    public CommaArrayTypeHandler(Class<?> type) {
        super(type);
    }

    public CommaArrayTypeHandler(Class<?> type, Field field) {
        super(type, field);
    }

    @Override
    public String[] parse(String json) {
        if (json == null || json.isEmpty()) {
            return new String[0];
        }
        return json.split(",");
    }

    @Override
    public String toJson(String[] obj) {
        if (obj == null) return "";
        return String.join(",", obj);
    }
}
