package com.stockrush.stockrush.config;

import com.stockrush.stockrush.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    StringRedisTemplate stringRedisTemplate;


    public RateLimitInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String userIdHeader = request.getHeader("X-User-Id");

        if (userIdHeader == null)return true;

        String rateLimitKey = "rate:" + userIdHeader;

        Long requestCount = stringRedisTemplate.opsForValue().increment(rateLimitKey);

        Long expiryTime = stringRedisTemplate.getExpire(rateLimitKey, TimeUnit.SECONDS);

        if (expiryTime == -1)stringRedisTemplate.expire(rateLimitKey, 10, TimeUnit.SECONDS);

        if (requestCount > 10) {
            throw new RateLimitExceededException("Rate limit exceeded try again in a few seconds.");
        }
        return true;
    }

}
