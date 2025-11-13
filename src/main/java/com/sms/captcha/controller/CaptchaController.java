package com.sms.captcha.controller;

import com.sms.captcha.service.CaptchaService;
import com.sms.captcha.service.SmsService;
import com.sms.captcha.util.ChineseCaptchaGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
public class CaptchaController {
    
    @Autowired
    private CaptchaService captchaService;
    
    @Autowired
    private SmsService smsService;
    
    // 首页
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    // 获取汉字图形验证码
    @GetMapping("/captcha")
    @ResponseBody
    public ResponseEntity<Map<String, String>> getCaptcha(HttpServletRequest request) {
        String sessionId = request.getSession().getId();
        ChineseCaptchaGenerator.CaptchaResult result = captchaService.generateCaptcha(sessionId);
        
        Map<String, String> response = new HashMap<>();
        response.put("image", result.getBase64Image());
        
        return ResponseEntity.ok(response);
    }
    
    // 发送短信验证码
    @PostMapping("/send-sms")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendSms(
            @RequestParam String phoneNumber,
            @RequestParam String captchaCode,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        String sessionId = request.getSession().getId();
        
        // 1. 验证图形验证码
        if (!captchaService.validateCaptcha(sessionId, captchaCode)) {
            response.put("success", false);
            response.put("message", "图形验证码错误");
            return ResponseEntity.badRequest().body(response);
        }
        
        // 2. 生成短信验证码
        String smsCode = smsService.generateSmsCode(phoneNumber);
        
        // 3. 发送短信
        smsService.sendSms(phoneNumber, smsCode);
        
        response.put("success", true);
        response.put("message", "短信发送成功");
        
        return ResponseEntity.ok(response);
    }
    
    // 验证短信验证码
    @PostMapping("/verify-sms")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> verifySms(
            @RequestParam String phoneNumber,
            @RequestParam String smsCode) {
        
        Map<String, Object> response = new HashMap<>();
        
        if (smsService.validateSmsCode(phoneNumber, smsCode)) {
            response.put("success", true);
            response.put("message", "验证成功");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "验证码错误或已过期");
            return ResponseEntity.badRequest().body(response);
        }
    }
}