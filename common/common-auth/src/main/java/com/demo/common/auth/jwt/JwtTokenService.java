package com.demo.common.auth.jwt;

import com.demo.common.auth.context.LoginUser;
import com.demo.common.core.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * JWT 令牌签发与解析。
 */
public class JwtTokenService {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenService.class);

    private static final int MIN_SECRET_BYTES = 32;

    private final JwtProperties properties;
    private final Key signingKey;

    public JwtTokenService(JwtProperties properties) {
        this.properties = properties;
        String secret = properties.getSecret();
        if (secret == null || secret.trim().isEmpty()
                || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("auth.jwt.secret 不能为空且长度不能少于 32 字节");
        }
        if (secret.startsWith("demo-only-secret")) {
            log.warn("当前使用演示 JWT 密钥，生产环境请通过 auth.jwt.secret 覆盖");
        }
        this.signingKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),
                SignatureAlgorithm.HS256.getJcaName());
    }

    public String createToken(LoginUser loginUser) {
        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + properties.getExpireSeconds() * 1000L);
        return Jwts.builder()
                .setSubject(String.valueOf(loginUser.getUserId()))
                .claim("name", loginUser.getName())
                .claim("realName", loginUser.getRealName())
                .setIssuedAt(issuedAt)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, signingKey)
                .compact();
    }

    public LoginUser parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(signingKey)
                    .parseClaimsJws(token)
                    .getBody();
            return new LoginUser(Long.valueOf(claims.getSubject()),
                    claims.get("name", String.class),
                    claims.get("realName", String.class));
        } catch (ExpiredJwtException ex) {
            throw new UnauthorizedException("登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("登录凭证无效");
        }
    }

    public long getExpireSeconds() {
        return properties.getExpireSeconds();
    }
}
