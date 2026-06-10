//package com.micro_platform.auth.support.handler;
//
//import cn.hutool.core.util.CharsetUtil;
//import cn.hutool.http.HttpUtil;
//import com.micro_platform.common.core.util.WebUtils;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
//
//import java.io.IOException;
//
///**
// * 包名称： com.micro_platform.auth.support.handler
// * 类名称：FormAuthenticationSuccessHandler
// * 类描述：TODO
// * 创建人：@author wangwenhao
// * 创建时间：2026-04-22 15:46
// *
// */
//@Slf4j
//public class FormAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
//
//    @Override
//    @SneakyThrows
//    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
//        log.debug("表单登录成功:{}", authentication.getName());
//
//        // 获取当前请求的context-path
//        String contextPath = request.getContextPath();
//
//        // 构建重定向URL，加入context-path
//        String url = HttpUtil.encodeParams(
//                String.format("%s/token/login?error=%s", contextPath, exception.getMessage()),
//                CharsetUtil.CHARSET_UTF_8);
//
//        try {
//            WebUtils.getResponse().sendRedirect(url);
//        }
//        catch (IOException e) {
//            log.error("重定向失败", e);
//        }
//    }
//}
