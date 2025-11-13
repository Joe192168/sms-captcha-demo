package com.sms.captcha.service;

import com.sms.captcha.util.ChineseCaptchaGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CaptchaService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Value("${captcha.width}")
    private int width;
    
    @Value("${captcha.height}")
    private int height;
    
    @Value("${captcha.length}")
    private int length;
    
    @Value("${captcha.expire-seconds}")
    private int expireSeconds;
    
    @Value("${captcha.font-size}")
    private int fontSize;
    
    // 生成汉字图形验证码
    public ChineseCaptchaGenerator.CaptchaResult generateCaptcha(String sessionId) {
        ChineseCaptchaGenerator.CaptchaResult result = 
            ChineseCaptchaGenerator.generate(width, height, length, fontSize);
        
        // 存储到Redis，设置过期时间
        String key = "captcha:" + sessionId;
        redisTemplate.opsForValue().set(key, result.getCode(), expireSeconds, TimeUnit.SECONDS);
        
        return result;
    }
    
    // 验证图形验证码
    public boolean validateCaptcha(String sessionId, String inputCode) {
        if (inputCode == null || inputCode.trim().isEmpty()) {
            return false;
        }
        
        String key = "captcha:" + sessionId;
        String storedCode = (String) redisTemplate.opsForValue().get(key);
        
        if (storedCode == null) {
            return false;
        }
        
        // 验证成功后删除验证码
        redisTemplate.delete(key);
        
        return storedCode.equals(inputCode.trim());
    }
}