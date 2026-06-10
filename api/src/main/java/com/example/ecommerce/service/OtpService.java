package com.example.ecommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.Duration;

@Service
public class OtpService {

    private static final Duration TTL = Duration.ofMinutes(5);

    @Autowired
    private StringRedisTemplate redisTemplate;

    public String generateAndSave(String email) {
        String otp = String.valueOf(
                new SecureRandom().nextInt(900000) + 100000
        );

        redisTemplate.opsForValue()
                .set("OTP:" + email, otp, TTL);

        return otp;
    }

    public boolean validate(String email, String code) {
        String key = "OTP:" + email;
        String saved = redisTemplate.opsForValue().get(key);

        if (saved == null || !saved.equals(code)) {
            return false;
        }

        redisTemplate.delete(key);
        return true;
    }
}

