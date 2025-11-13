package com.sms.captcha.service;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class SmsService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Value("${sms.code-length}")
    private int codeLength;
    
    @Value("${sms.expire-seconds}")
    private int expireSeconds;
    
    // 生成短信验证码
    public String generateSmsCode(String phoneNumber) {
        String smsCode = RandomStringUtils.randomNumeric(codeLength);
        
        // 存储到Redis，设置过期时间
        String key = "sms:" + phoneNumber;
        redisTemplate.opsForValue().set(key, smsCode, expireSeconds, TimeUnit.SECONDS);
        
        return smsCode;
    }
    
    // 验证短信验证码
    public boolean validateSmsCode(String phoneNumber, String inputCode) {
        if (inputCode == null || inputCode.trim().isEmpty()) {
            return false;
        }
        
        String key = "sms:" + phoneNumber;
        String storedCode = (String) redisTemplate.opsForValue().get(key);
        
        if (storedCode == null) {
            return false;
        }
        
        // 验证成功后删除验证码
        redisTemplate.delete(key);
        
        return storedCode.equals(inputCode.trim());
    }
    
    // 模拟发送短信
    public void sendSms(String phoneNumber, String code) {
        // 这里模拟发送短信，实际项目中应接入短信服务商API
        System.out.println("发送短信到 " + phoneNumber + "，验证码：" + code);
        
        // 模拟发送延迟
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}