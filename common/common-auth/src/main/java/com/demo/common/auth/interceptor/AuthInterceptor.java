package com.demo.common.auth.interceptor;

import com.demo.common.auth.annotation.Anonymous;
import com.demo.common.auth.config.AuthProperties;
import com.demo.common.auth.context.LoginUser;
import com.demo.common.auth.context.UserContext;
import com.demo.common.auth.jwt.JwtProperties;
import com.demo.common.auth.jwt.JwtTokenService;
import com.demo.common.core.exception.UnauthorizedException;
import com.demo.common.core.result.CommonResultCode;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录校验拦截器：解析 JWT 并写入 UserContext。
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final String OPTIONS = "OPTIONS";

    private final JwtTokenService jwtTokenService;
    private final JwtProperties jwtProperties;
    private final AuthProperties authProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public AuthInterceptor(JwtTokenService jwtTokenService,
                           JwtProperties jwtProperties,
                           AuthProperties authProperties) {
        this.jwtTokenService = jwtTokenService;
        this.jwtProperties = jwtProperties;
        this.authProperties = authProperties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        if (OPTIONS.equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (isExcluded(request.getRequestURI())) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        if (handlerMethod.hasMethodAnnotation(Anonymous.class)
                || handlerMethod.getBeanType().isAnnotationPresent(Anonymous.class)) {
            return true;
        }
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            throw new UnauthorizedException(CommonResultCode.UNAUTHORIZED);
        }
        LoginUser loginUser = jwtTokenService.parseToken(token);
        UserContext.set(loginUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isExcluded(String requestUri) {
        if (authProperties.getExcludePaths() == null || authProperties.getExcludePaths().isEmpty()) {
            return false;
        }
        for (String pattern : authProperties.getExcludePaths()) {
            if (pathMatcher.match(pattern, requestUri)) {
                return true;
            }
        }
        return false;
    }

    private String resolveToken(HttpServletRequest request) {
        String raw = request.getHeader(jwtProperties.getHeaderName());
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String prefix = jwtProperties.getTokenPrefix();
        if (StringUtils.hasText(prefix)) {
            String normalized = prefix.trim();
            if (raw.regionMatches(true, 0, normalized, 0, normalized.length())) {
                return raw.substring(normalized.length()).trim();
            }
        }
        return raw.trim();
    }
}
