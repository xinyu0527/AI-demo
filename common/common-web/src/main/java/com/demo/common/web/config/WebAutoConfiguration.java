package com.demo.common.web.config;

import com.demo.common.web.advice.GlobalExceptionHandler;
import com.demo.common.web.advice.ResultResponseAdvice;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Import;

/**
 * Web 公共能力自动配置：全局异常、统一返回兜底、Jackson 配置。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import({GlobalExceptionHandler.class, ResultResponseAdvice.class, JacksonConfig.class})
public class WebAutoConfiguration {
}
