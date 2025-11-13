package com.sms.captcha;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmsCaptchaDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmsCaptchaDemoApplication.class, args);
        System.out.println("短信验证码服务启动成功！访问地址: http://localhost:8080");
    }

}
