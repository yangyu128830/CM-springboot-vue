package com.test.bigevent.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtil {
    private static final String KEY = "231046";

    // 生成token，将claims直接作为顶层字段
    public static String genToken(Map<String, Object> claims) {
        // 确保isSuperAdmin不为null，默认为false
        Boolean isSuperAdmin = claims.get("isSuperAdmin") != null ? 
            Boolean.valueOf(claims.get("isSuperAdmin").toString()) : false;
        
        return JWT.create()
                .withClaim("userId", claims.get("userId").toString())
                .withClaim("username", claims.get("username").toString())
                .withClaim("isSuperAdmin", isSuperAdmin)
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // 24小时过期
                .sign(Algorithm.HMAC256(KEY));
    }

    // 解析token，返回claims Map
    public static Map<String, Object> parseToken(String token) {
        try {
            DecodedJWT jwt = JWT.require(Algorithm.HMAC256(KEY))
                    .build()
                    .verify(token);
            
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", jwt.getClaim("userId").asString());
            claims.put("username", jwt.getClaim("username").asString());
            // 确保解析时也处理null值
            Boolean isSuperAdmin = jwt.getClaim("isSuperAdmin").asBoolean();
            claims.put("isSuperAdmin", isSuperAdmin != null ? isSuperAdmin : false);
            
            return claims;
        } catch (Exception e) {
            System.err.println("JWT解析失败: " + e.getMessage());
            return null;
        }
    }
}
