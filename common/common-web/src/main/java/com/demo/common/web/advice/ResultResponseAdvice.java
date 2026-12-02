package com.demo.common.web.advice;

import com.demo.common.core.result.Result;
import com.demo.common.web.annotation.RawResult;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;

/**
 * 对未显式返回 Result 的 JSON 接口做统一包装兜底。
 */
@RestControllerAdvice
public class ResultResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        if (returnType.hasMethodAnnotation(RawResult.class)) {
            return false;
        }
        Class<?> containingClass = returnType.getContainingClass();
        return containingClass == null || !containingClass.isAnnotationPresent(RawResult.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof Result) {
            return body;
        }
        if (returnType.getParameterType() == String.class) {
            return body;
        }
        if (body instanceof byte[] || body instanceof Resource || body instanceof InputStream) {
            return body;
        }
        if (response instanceof ServletServerHttpResponse) {
            HttpServletResponse servletResponse = ((ServletServerHttpResponse) response).getServletResponse();
            int status = servletResponse.getStatus();
            if (status < 200 || status >= 300) {
                return body;
            }
        }
        Class<?> containingClass = returnType.getContainingClass();
        if (containingClass != null && containingClass.getName().contains("BasicErrorController")) {
            return body;
        }
        return Result.success(body);
    }
}
